package java.util.regex;

/**
 * Iterative backtracking bytecode VM for {@link RegexProgram}.
 * Uses explicit heap-allocated choice and undo stacks so call-stack depth is O(1) regardless of input length.
 */
final class RegexVm {
    // Frame kinds on the choice stack
    private static final int FR_CHOICE = 0;           // f1=pc, f2=pos
    private static final int FR_ATOMIC = 1;           // marker only
    private static final int FR_LOOKAHEAD = 2;        // f1=afterPc, f2=savedPos, f3=positive(1/0), f4=savedLimit, f5=savedInTransparentLook
    private static final int FR_LOOKBEHIND = 3;       // f1=afterPc, f2=targetEnd, f3=curStart, f4=minStart, f5=subPc, f6=(positive<<1)|savedInTransparentLook
    private static final int FR_REP_GREEDY = 4;       // f1=nextPc, f2=curPos, f3=startPos, f4=stepsRemaining
    private static final int FR_REP_RELUCTANT = 5;    // f1=nextPc, f2=curPos, f3=predIdx, f4=remaining
    private static final int FR_LOOP_REL_CONT = 6;    // f1=bodyPc, f2=pos, f3=loopIdx, f4=nextCount
    private static final int FR_POSS_ITER = 7;        // f1=exitPc(-1 if <min), f2=savedPos
    private static final int FR_POST_GROUP = 8;       // f1=groupIdx(1-based), f2=start, f3=end
    private static final int FR_GREEDY_ZERO = 9;      // f1=exitPc, f2=pos, f3=loopIdx, f4=triedZero(0/1)

    // Match context
    private RegexProgram prog;
    private CharSequence text;
    private int textLen;
    private int from;
    private int to;
    private int oldLast;
    private boolean transparentBounds;
    private boolean anchoringBounds;
    private boolean fullMatch;

    // Output match state
    boolean hitEnd;
    boolean requireEnd;
    int matchStart;
    int matchEnd;

    // Unified undoable register file:
    //   [0 .. 2*G - 1]              : groups[0..G-1] start & end
    //   [2*G .. 3*G - 1]            : groupOpen[0..G-1]
    //   [3*G .. 3*G + L - 1]        : loopCount[0..L-1]
    //   [3*G + L .. 3*G + 2L - 1]   : loopStart[0..L-1]
    //   [3*G + 2L .. 3*G + 3L - 1]  : loopUndo[0..L-1]
    private int[] state = new int[0];
    private int groupOffset;
    private int openOffset;
    private int loopCountOffset;
    private int loopStartOffset;
    private int loopUndoOffset;

    // Undo trail
    private int[] undoSlot = new int[64];
    private int[] undoOld = new int[64];
    private int undoTop;

    // Choice stack
    private int[] frKind = new int[64];
    private int[] frUndo = new int[64];
    private int[] fr1 = new int[64];
    private int[] fr2 = new int[64];
    private int[] fr3 = new int[64];
    private int[] fr4 = new int[64];
    private int[] fr5 = new int[64];
    private int[] fr6 = new int[64];
    private int frTop;

    void configure(
            RegexProgram prog, CharSequence text, int from, int to, int oldLast,
            boolean transparentBounds, boolean anchoringBounds) {
        this.prog = prog;
        this.text = text;
        this.textLen = text.length();
        this.from = from;
        this.to = to;
        this.oldLast = oldLast;
        this.transparentBounds = transparentBounds;
        this.anchoringBounds = anchoringBounds;

        int g = prog.groupCount;
        int l = prog.loopCount;
        this.groupOffset = 0;
        this.openOffset = 2 * g;
        this.loopCountOffset = 3 * g;
        this.loopStartOffset = 3 * g + l;
        this.loopUndoOffset = 3 * g + 2 * l;
        int total = 3 * g + 3 * l;
        if (state.length < total) state = new int[total];
    }

    boolean matchAt(int startPos, boolean fullMatch, int[] outGroups) {
        this.fullMatch = fullMatch;
        this.hitEnd = false;
        this.requireEnd = false;
        resetGroups();
        return runFrom(startPos, outGroups);
    }

    boolean searchFrom(int startPos, int[] outGroups) {
        this.fullMatch = false;
        this.hitEnd = false;
        this.requireEnd = false;
        resetGroups();
        int sa = prog.startAnchor;
        if (sa >= 0) {
            int onlyPos;
            if (sa == RegexProgram.ANC_PREV_MATCH) {
                onlyPos = oldLast;
            } else {
                onlyPos = anchoringBounds ? from : 0;
            }
            if (onlyPos < startPos || onlyPos > to) return false;
            return runFrom(onlyPos, outGroups);
        }
        for (int i = startPos; i <= to; i++) {
            if (runFrom(i, outGroups)) return true;
        }
        this.hitEnd = true;
        return false;
    }

    private void resetGroups() {
        int g = prog.groupCount;
        for (int i = 0; i < 2 * g; i++) state[i] = -1;
    }

    private boolean runFrom(int startPos, int[] outGroups) {
        int g = prog.groupCount;
        for (int i = openOffset; i < loopCountOffset; i++) state[i] = -1;
        for (int i = loopCountOffset; i < loopUndoOffset + prog.loopCount; i++) state[i] = 0;
        undoTop = 0;
        frTop = 0;

        int pc = 0;
        int pos = startPos;
        int limit = to;
        boolean inTransparentLook = false;
        int[] ops = prog.ops;
        int[] a1 = prog.arg1;
        int[] a2 = prog.arg2;
        int[] a3 = prog.arg3;
        CharPred[] preds = prog.preds;

        while (true) {
            boolean fail = false;
            switch (ops[pc]) {
                case RegexProgram.OP_ACCEPT: {
                    if (fullMatch && pos != to) {
                        fail = true;
                    } else {
                        matchStart = startPos;
                        matchEnd = pos;
                        outGroups[0] = startPos;
                        outGroups[1] = pos;
                        for (int i = 0; i < 2 * g; i++) {
                            outGroups[2 + i] = state[i];
                        }
                        for (int fi = frTop - 1; fi >= 0; fi--) {
                            if (frKind[fi] == FR_POST_GROUP) {
                                int gi = fr1[fi] - 1;
                                outGroups[2 + 2 * gi] = fr2[fi];
                                outGroups[2 + 2 * gi + 1] = fr3[fi];
                            }
                        }
                        return true;
                    }
                    break;
                }

                case RegexProgram.OP_FAIL: {
                    fail = true;
                    break;
                }

                case RegexProgram.OP_CHAR: {
                    int cp = readCpWithin(pos, limit);
                    if (cp < 0) {
                        fail = true;
                    } else if (matchChar(cp, a1[pc], a2[pc])) {
                        pos += Character.charCount(cp);
                        pc++;
                    } else {
                        fail = true;
                    }
                    break;
                }

                case RegexProgram.OP_LITERAL: {
                    String lit = prog.literals[a1[pc]];
                    int cm = a2[pc];
                    int lLen = lit.length();
                    int p = pos;
                    int li = 0;
                    boolean ok = true;
                    while (li < lLen) {
                        int tcp = readCpWithin(p, limit);
                        if (tcp < 0) {
                            ok = false;
                            break;
                        }
                        int lcp = lit.codePointAt(li);
                        if (!matchChar(tcp, lcp, cm)) {
                            ok = false;
                            break;
                        }
                        li += Character.charCount(lcp);
                        p += Character.charCount(tcp);
                    }
                    if (ok) {
                        pos = p;
                        pc++;
                    } else {
                        fail = true;
                    }
                    break;
                }

                case RegexProgram.OP_PRED: {
                    int cp = readCpWithin(pos, limit);
                    if (cp < 0) {
                        fail = true;
                    } else if (preds[a1[pc]].test(cp)) {
                        pos += Character.charCount(cp);
                        pc++;
                    } else {
                        fail = true;
                    }
                    break;
                }

                case RegexProgram.OP_LINEBREAK: {
                    if (pos >= limit) {
                        if (pos >= to) hitEnd = true;
                        fail = true;
                    } else {
                        char c = text.charAt(pos);
                        if (c == '\r') {
                            if (pos + 1 < limit && text.charAt(pos + 1) == '\n') {
                                pos += 2;
                            } else {
                                if (pos + 1 >= to) hitEnd = true;
                                pos += 1;
                            }
                            pc++;
                        } else if (c == '\n' || c == 0x0B || c == '\f' || c == 0x85 || c == 0x2028 || c == 0x2029) {
                            pos += 1;
                            pc++;
                        } else {
                            fail = true;
                        }
                    }
                    break;
                }

                case RegexProgram.OP_GRAPHEME: {
                    if (pos >= limit) {
                        if (pos >= to) hitEnd = true;
                        fail = true;
                    } else {
                        pos = advanceGrapheme(pos, limit);
                        pc++;
                    }
                    break;
                }

                case RegexProgram.OP_BACKREF: {
                    int gi = a1[pc] - 1;
                    int cm = a2[pc];
                    int gs = state[2 * gi];
                    int ge = state[2 * gi + 1];
                    if (gs < 0 || ge < 0) {
                        fail = true;
                    } else {
                        int gLen = ge - gs;
                        if (pos + gLen > limit) {
                            if (pos + gLen > to) hitEnd = true;
                            fail = true;
                            break;
                        }
                        int p = pos;
                        int gp = gs;
                        boolean ok = true;
                        while (gp < ge) {
                            int gcp = codePointAt(gp, ge);
                            int tcp = readCpWithin(p, limit);
                            if (tcp < 0 || !matchChar(tcp, gcp, cm)) {
                                ok = false;
                                break;
                            }
                            gp += Character.charCount(gcp);
                            p += Character.charCount(tcp);
                        }
                        if (ok) {
                            pos = p;
                            pc++;
                        } else {
                            fail = true;
                        }
                    }
                    break;
                }

                case RegexProgram.OP_ANCHOR: {
                    if (checkAnchor(a1[pc], a2[pc], pos, limit, inTransparentLook)) {
                        pc++;
                    } else {
                        fail = true;
                    }
                    break;
                }

                case RegexProgram.OP_GROUP_OPEN: {
                    int gi = a1[pc] - 1;
                    setState(openOffset + gi, pos);
                    pc++;
                    break;
                }

                case RegexProgram.OP_GROUP_CLOSE: {
                    int gi = a1[pc] - 1;
                    int s = state[openOffset + gi];
                    setState(2 * gi, s);
                    setState(2 * gi + 1, pos);
                    pc++;
                    break;
                }

                case RegexProgram.OP_JMP: {
                    pc = a1[pc];
                    break;
                }

                case RegexProgram.OP_SPLIT: {
                    pushFrame(FR_CHOICE, a2[pc], pos, 0, 0, 0, 0);
                    pc = a1[pc];
                    break;
                }

                case RegexProgram.OP_ATOMIC_BEGIN: {
                    pushFrame(FR_ATOMIC, 0, 0, 0, 0, 0, 0);
                    pc++;
                    break;
                }

                case RegexProgram.OP_ATOMIC_END: {
                    // Discard choices back to matching FR_ATOMIC and commit group writes made inside it.
                    while (frTop > 0 && frKind[frTop - 1] != FR_ATOMIC) {
                        frTop--;
                        if (frKind[frTop] == FR_POST_GROUP) {
                            int gi = fr1[frTop] - 1;
                            state[2 * gi] = fr2[frTop];
                            state[2 * gi + 1] = fr3[frTop];
                        }
                    }
                    if (frTop > 0) {
                        frTop--;
                        commitGroupsSince(frUndo[frTop]);
                    }
                    pc++;
                    break;
                }

                case RegexProgram.OP_LOOKAHEAD: {
                    int subPc = a1[pc];
                    int afterPc = a2[pc];
                    int positive = a3[pc];
                    if (positive == 0 && pos == to) {
                        requireEnd = true;
                    }
                    pushFrame(FR_LOOKAHEAD, afterPc, pos, positive, limit, inTransparentLook ? 1 : 0, 0);
                    if (transparentBounds) {
                        limit = textLen;
                    }
                    pc = subPc;
                    break;
                }

                case RegexProgram.OP_LOOK_SUCCEED: {
                    // Find matching FR_LOOKAHEAD
                    while (frTop > 0 && frKind[frTop - 1] != FR_LOOKAHEAD) {
                        frTop--;
                        if (frKind[frTop] == FR_POST_GROUP) {
                            int gi = fr1[frTop] - 1;
                            state[2 * gi] = fr2[frTop];
                            state[2 * gi + 1] = fr3[frTop];
                        }
                    }
                    frTop--;
                    int afterPc = fr1[frTop];
                    int savedPos = fr2[frTop];
                    int positive = fr3[frTop];
                    limit = fr4[frTop];
                    inTransparentLook = fr5[frTop] != 0;
                    int savedUndo = frUndo[frTop];
                    if (positive != 0) {
                        commitGroupsSince(savedUndo);
                        pos = savedPos;
                        pc = afterPc;
                    } else {
                        commitGroupsAndUnwindOthers(savedUndo);
                        fail = true;
                    }
                    break;
                }

                case RegexProgram.OP_LOOKBEHIND: {
                    int subPc = a1[pc];
                    int afterPc = a2[pc];
                    int lbIdx = a3[pc];
                    int minL = prog.lbMin[lbIdx];
                    int maxL = prog.lbMax[lbIdx];
                    boolean positive = prog.lbPositive[lbIdx];
                    int lbLimit = transparentBounds ? 0 : from;
                    int start = pos - minL;
                    int minStart = (maxL == Integer.MAX_VALUE) ? lbLimit : Math.max(lbLimit, pos - maxL);
                    if (start < minStart) {
                        if (positive) {
                            fail = true;
                        } else {
                            pc = afterPc;
                        }
                    } else {
                        int flags6 = (positive ? 2 : 0) | (inTransparentLook ? 1 : 0);
                        pushFrame(FR_LOOKBEHIND, afterPc, pos, start, minStart, subPc, flags6);
                        if (transparentBounds) {
                            limit = textLen;
                            inTransparentLook = true;
                        }
                        pos = start;
                        pc = subPc;
                    }
                    break;
                }

                case RegexProgram.OP_LOOKBEHIND_CHECK: {
                    // Find nearest FR_LOOKBEHIND on stack
                    int idx = frTop - 1;
                    while (idx >= 0 && frKind[idx] != FR_LOOKBEHIND) idx--;
                    int targetEnd = fr2[idx];
                    if (pos != targetEnd) {
                        fail = true;
                    } else {
                        // Lookbehind subpattern matched ending at targetEnd!
                        frTop = idx;
                        int afterPc = fr1[idx];
                        int flags6 = fr6[idx];
                        boolean positive = (flags6 & 2) != 0;
                        inTransparentLook = (flags6 & 1) != 0;
                        limit = inTransparentLook ? textLen : to;
                        int savedUndo = frUndo[idx];
                        if (positive) {
                            commitGroupsSince(savedUndo);
                            pos = targetEnd;
                            pc = afterPc;
                        } else {
                            commitGroupsAndUnwindOthers(savedUndo);
                            fail = true;
                        }
                    }
                    break;
                }

                case RegexProgram.OP_REPEAT_PRED: {
                    int predIdx = a1[pc];
                    int repIdx = a2[pc];
                    CharPred pred = preds[predIdx];
                    int min = prog.repMin[repIdx];
                    int max = prog.repMax[repIdx];
                    int mode = prog.repMode[repIdx];
                    int startP = pos;
                    if (mode == RegexProgram.QUANT_POSSESSIVE) {
                        int count = 0;
                        while (count < max) {
                            int cp = readCpWithin(pos, limit);
                            if (cp < 0 || !pred.test(cp)) break;
                            pos += Character.charCount(cp);
                            count++;
                        }
                        if (count < min) {
                            fail = true;
                        } else {
                            pc++;
                        }
                    } else if (mode == RegexProgram.QUANT_GREEDY) {
                        int count = 0;
                        while (count < max) {
                            int cp = readCpWithin(pos, limit);
                            if (cp < 0 || !pred.test(cp)) break;
                            pos += Character.charCount(cp);
                            count++;
                        }
                        if (count < min) {
                            fail = true;
                        } else {
                            if (count > min) {
                                pushFrame(FR_REP_GREEDY, pc + 1, pos, startP, count - min, 0, 0);
                            }
                            pc++;
                        }
                    } else {
                        // RELUCTANT
                        int count = 0;
                        while (count < min) {
                            int cp = readCpWithin(pos, limit);
                            if (cp < 0 || !pred.test(cp)) break;
                            pos += Character.charCount(cp);
                            count++;
                        }
                        if (count < min) {
                            fail = true;
                        } else {
                            if (min < max) {
                                pushFrame(FR_REP_RELUCTANT, pc + 1, pos, predIdx, max - min, 0, 0);
                            }
                            pc++;
                        }
                    }
                    break;
                }

                case RegexProgram.OP_LOOP_ENTER: {
                    int lIdx = a1[pc];
                    int exitPc = a2[pc];
                    int repIdx = a3[pc];
                    int min = prog.repMin[repIdx];
                    int max = prog.repMax[repIdx];
                    int mode = prog.repMode[repIdx];
                    if (max == 0) {
                        pc = exitPc;
                    } else if (mode == RegexProgram.QUANT_GREEDY) {
                        if (min == 0) {
                            if (prog.repAtomicBody[repIdx]) {
                                pushFrame(FR_GREEDY_ZERO, exitPc, pos, lIdx, 0, 0, 0);
                            } else {
                                pushFrame(FR_CHOICE, exitPc, pos, 0, 0, 0, 0);
                            }
                        }
                        setState(loopCountOffset + lIdx, 0);
                        setState(loopStartOffset + lIdx, pos);
                        setState(loopUndoOffset + lIdx, undoTop);
                        pc++;
                    } else if (mode == RegexProgram.QUANT_RELUCTANT) {
                        setState(loopCountOffset + lIdx, 0);
                        setState(loopStartOffset + lIdx, pos);
                        setState(loopUndoOffset + lIdx, undoTop);
                        if (min == 0) {
                            pushFrame(FR_CHOICE, pc + 1, pos, 0, 0, 0, 0);
                            pc = exitPc;
                        } else {
                            pc++;
                        }
                    } else {
                        // POSSESSIVE
                        setState(loopCountOffset + lIdx, 0);
                        setState(loopStartOffset + lIdx, pos);
                        pushFrame(FR_POSS_ITER, min == 0 ? exitPc : -1, pos, 0, 0, 0, 0);
                        pc++;
                    }
                    break;
                }

                case RegexProgram.OP_LOOP_NEXT: {
                    int lIdx = a1[pc];
                    int bodyPc = a2[pc];
                    int repIdx = a3[pc];
                    int min = prog.repMin[repIdx];
                    int max = prog.repMax[repIdx];
                    int mode = prog.repMode[repIdx];
                    int startP = state[loopStartOffset + lIdx];
                    int count = state[loopCountOffset + lIdx] + 1;
                    boolean zeroLen = (pos == startP);

                    if (mode == RegexProgram.QUANT_POSSESSIVE) {
                        // Commit this iteration: discard choices back to FR_POSS_ITER and commit group writes.
                        while (frTop > 0 && frKind[frTop - 1] != FR_POSS_ITER) {
                            frTop--;
                        }
                        if (frTop > 0) {
                            frTop--;
                            commitGroupsSince(frUndo[frTop]);
                        }
                        if (zeroLen || count == max) {
                            pc++;
                        } else {
                            setState(loopCountOffset + lIdx, count);
                            setState(loopStartOffset + lIdx, pos);
                            pushFrame(FR_POSS_ITER, count >= min ? pc + 1 : -1, pos, 0, 0, 0, 0);
                            pc = bodyPc;
                        }
                    } else {
                        int commitMode = prog.repCommitMode[repIdx];
                        boolean atomicBody = prog.repAtomicBody[repIdx];
                        if (commitMode >= 0) {
                            commitGroupsExcept(state[loopUndoOffset + lIdx], commitMode);
                        }
                        if (zeroLen) {
                            if ((commitMode >= 0 || atomicBody) && count < min) {
                                setState(loopCountOffset + lIdx, count);
                                setState(loopStartOffset + lIdx, pos);
                                setState(loopUndoOffset + lIdx, undoTop);
                                pc = bodyPc;
                            } else if (commitMode >= 0 && mode == RegexProgram.QUANT_RELUCTANT && count > min) {
                                fail = true;
                            } else if (commitMode > 0 && count == 1 && min == 0) {
                                fail = true;
                            } else {
                                if (atomicBody && mode == RegexProgram.QUANT_GREEDY && count == 1 && min == 0) {
                                    // Mark this atomic loop's 0-iteration fallback as already tried at this position.
                                    for (int fi = frTop - 1; fi >= 0; fi--) {
                                        if (frKind[fi] == FR_GREEDY_ZERO && fr3[fi] == lIdx && fr2[fi] == pos) {
                                            fr4[fi] = 1;
                                            break;
                                        }
                                    }
                                }
                                pc++;
                            }
                        } else if (count == max) {
                            if (commitMode > 0 && mode == RegexProgram.QUANT_GREEDY && count > min) {
                                int gi = commitMode - 1;
                                pushFrame(FR_POST_GROUP, commitMode, state[2 * gi], state[2 * gi + 1], 0, 0, 0);
                            }
                            pc++;
                        } else if (count < min) {
                            setState(loopCountOffset + lIdx, count);
                            setState(loopStartOffset + lIdx, pos);
                            setState(loopUndoOffset + lIdx, undoTop);
                            pc = bodyPc;
                        } else if (mode == RegexProgram.QUANT_GREEDY) {
                            if (commitMode > 0 && count > min) {
                                int gi = commitMode - 1;
                                pushFrame(FR_CHOICE, pc + 1, pos, commitMode, state[2 * gi], state[2 * gi + 1], 0);
                            } else {
                                pushFrame(FR_CHOICE, pc + 1, pos, 0, 0, 0, 0);
                            }
                            setState(loopCountOffset + lIdx, count);
                            setState(loopStartOffset + lIdx, pos);
                            setState(loopUndoOffset + lIdx, undoTop);
                            pc = bodyPc;
                        } else {
                            // RELUCTANT
                            pushFrame(FR_LOOP_REL_CONT, bodyPc, pos, lIdx, count, 0, 0);
                            pc++;
                        }
                    }
                    break;
                }

                default:
                    throw new IllegalStateException("Unknown opcode " + ops[pc]);
            }

            if (fail) {
                boolean resumed = false;
                while (frTop > 0) {
                    int top = frTop - 1;
                    int kind = frKind[top];
                    if (kind == FR_CHOICE) {
                        frTop--;
                        unwind(frUndo[top]);
                        pc = fr1[top];
                        pos = fr2[top];
                        int postG = fr3[top];
                        if (postG > 0) {
                            pushFrame(FR_POST_GROUP, postG, fr4[top], fr5[top], 0, 0, 0);
                        }
                        resumed = true;
                        break;
                    } else if (kind == FR_GREEDY_ZERO) {
                        frTop--;
                        unwind(frUndo[top]);
                        if (fr4[top] == 0) {
                            pc = fr1[top];
                            pos = fr2[top];
                            resumed = true;
                            break;
                        }
                    } else if (kind == FR_ATOMIC || kind == FR_POST_GROUP) {
                        frTop--;
                    } else if (kind == FR_LOOKAHEAD) {
                        frTop--;
                        unwind(frUndo[top]);
                        limit = fr4[top];
                        inTransparentLook = fr5[top] != 0;
                        if (fr3[top] == 0) {
                            // Negative lookahead succeeded because subpattern failed!
                            pc = fr1[top];
                            pos = fr2[top];
                            resumed = true;
                            break;
                        }
                    } else if (kind == FR_LOOKBEHIND) {
                        unwind(frUndo[top]);
                        int nextStart = fr3[top] - 1;
                        int minStart = fr4[top];
                        if (nextStart >= minStart) {
                            fr3[top] = nextStart;
                            pos = nextStart;
                            pc = fr5[top];
                            resumed = true;
                            break;
                        }
                        frTop--;
                        int flags6 = fr6[top];
                        inTransparentLook = (flags6 & 1) != 0;
                        limit = inTransparentLook ? textLen : to;
                        if ((flags6 & 2) == 0) {
                            // Negative lookbehind succeeded!
                            pc = fr1[top];
                            pos = fr2[top];
                            resumed = true;
                            break;
                        }
                    } else if (kind == FR_REP_GREEDY) {
                        unwind(frUndo[top]);
                        int curP = fr2[top];
                        int startP = fr3[top];
                        int prevP = curP - 1;
                        if (prevP > startP && Character.isLowSurrogate(text.charAt(prevP))
                                && Character.isHighSurrogate(text.charAt(prevP - 1))) {
                            prevP--;
                        }
                        int rem = fr4[top] - 1;
                        if (rem > 0) {
                            fr2[top] = prevP;
                            fr4[top] = rem;
                        } else {
                            frTop--;
                        }
                        pos = prevP;
                        pc = fr1[top];
                        resumed = true;
                        break;
                    } else if (kind == FR_REP_RELUCTANT) {
                        unwind(frUndo[top]);
                        int curP = fr2[top];
                        int cp = readCpWithin(curP, limit);
                        if (cp < 0 || !preds[fr3[top]].test(cp)) {
                            frTop--;
                            continue;
                        }
                        int nextP = curP + Character.charCount(cp);
                        int rem = fr4[top] - 1;
                        if (rem > 0) {
                            fr2[top] = nextP;
                            fr4[top] = rem;
                        } else {
                            frTop--;
                        }
                        pos = nextP;
                        pc = fr1[top];
                        resumed = true;
                        break;
                    } else if (kind == FR_LOOP_REL_CONT) {
                        frTop--;
                        unwind(frUndo[top]);
                        int bodyPc = fr1[top];
                        int p = fr2[top];
                        int lIdx = fr3[top];
                        int count = fr4[top];
                        setState(loopCountOffset + lIdx, count);
                        setState(loopStartOffset + lIdx, p);
                        setState(loopUndoOffset + lIdx, undoTop);
                        pos = p;
                        pc = bodyPc;
                        resumed = true;
                        break;
                    } else if (kind == FR_POSS_ITER) {
                        frTop--;
                        unwind(frUndo[top]);
                        int exitPc = fr1[top];
                        if (exitPc >= 0) {
                            pos = fr2[top];
                            pc = exitPc;
                            resumed = true;
                            break;
                        }
                    }
                }
                if (!resumed) {
                    unwind(0);
                    return false;
                }
            }
        }
    }

    // ---- Character & anchor helpers ----

    /** Reads the code point at index in the full text, returning -1 (and setting hitEnd if past to) if it does not fit within limit. */
    private int readCpWithin(int index, int limit) {
        if (index >= limit) {
            if (index >= to) hitEnd = true;
            return -1;
        }
        int cp = codePointAt(index, textLen);
        int cc = Character.charCount(cp);
        if (index + cc > limit) {
            if (index + cc > to) hitEnd = true;
            return -1;
        }
        return cp;
    }

    private int codePointAt(int index, int limit) {
        char c1 = text.charAt(index);
        if (Character.isHighSurrogate(c1) && index + 1 < limit) {
            char c2 = text.charAt(index + 1);
            if (Character.isLowSurrogate(c2)) {
                return Character.toCodePoint(c1, c2);
            }
        }
        return c1;
    }

    private int codePointBefore(int index, int limit) {
        char c2 = text.charAt(index - 1);
        if (Character.isLowSurrogate(c2) && index - 2 >= limit) {
            char c1 = text.charAt(index - 2);
            if (Character.isHighSurrogate(c1)) {
                return Character.toCodePoint(c1, c2);
            }
        }
        return c2;
    }

    private static boolean matchChar(int actual, int expected, int caseMode) {
        if (caseMode == RegexProgram.CASE_EXACT) return actual == expected;
        if (caseMode == RegexProgram.CASE_ASCII) return CharPred.equalsIgnoreCaseAscii(actual, expected);
        return CharPred.equalsIgnoreCaseUnicode(actual, expected);
    }

    private boolean checkAnchor(int kind, int flag, int pos, int limit, boolean inTransparentLook) {
        int startAnchor = (anchoringBounds && !inTransparentLook) ? from : 0;
        int endAnchor = anchoringBounds ? limit : textLen;
        int startVis = transparentBounds ? 0 : from;
        int endVis = transparentBounds ? textLen : to;

        switch (kind) {
            case RegexProgram.ANC_BEGIN:
                return pos == startAnchor;

            case RegexProgram.ANC_BOL:
                return pos == startAnchor;

            case RegexProgram.ANC_BOL_ML: {
                if (pos >= endAnchor) {
                    if (pos >= to) hitEnd = true;
                    return false;
                }
                if (pos == startAnchor) return true;
                if (pos > startAnchor) {
                    boolean unix = flag != 0;
                    char prev = text.charAt(pos - 1);
                    if (prev == '\n') return true;
                    if (!unix) {
                        if (prev == '\r') {
                            // Do not match between \r and \n
                            if (pos < endAnchor && text.charAt(pos) == '\n') return false;
                            return true;
                        }
                        if (prev == 0x85 || prev == 0x2028 || prev == 0x2029) return true;
                    }
                }
                return false;
            }

            case RegexProgram.ANC_END: {
                if (pos >= to) hitEnd = true;
                return pos == endAnchor;
            }

            case RegexProgram.ANC_EOL:
            case RegexProgram.ANC_END_LF: {
                boolean unix = flag != 0;
                if (pos == endAnchor) {
                    hitEnd = true;
                    requireEnd = true;
                    return true;
                }
                if (pos < endAnchor) {
                    char c = text.charAt(pos);
                    if (c == '\n' && pos + 1 == endAnchor) {
                        hitEnd = true;
                        requireEnd = true;
                        return true;
                    }
                    if (!unix) {
                        if (c == '\r') {
                            if (pos + 1 == endAnchor) {
                                hitEnd = true;
                                requireEnd = true;
                                return true;
                            }
                            if (pos + 2 == endAnchor && text.charAt(pos + 1) == '\n') {
                                hitEnd = true;
                                requireEnd = true;
                                return true;
                            }
                        } else if ((c == 0x85 || c == 0x2028 || c == 0x2029) && pos + 1 == endAnchor) {
                            hitEnd = true;
                            requireEnd = true;
                            return true;
                        }
                    }
                }
                return false;
            }

            case RegexProgram.ANC_EOL_ML: {
                boolean unix = flag != 0;
                if (pos == endAnchor) {
                    hitEnd = true;
                    requireEnd = true;
                    return true;
                }
                if (pos < endAnchor) {
                    char c = text.charAt(pos);
                    if (c == '\n') {
                        if (!unix && pos > startVis && text.charAt(pos - 1) == '\r') return false;
                        return true;
                    }
                    if (!unix && (c == '\r' || c == 0x85 || c == 0x2028 || c == 0x2029)) {
                        return true;
                    }
                }
                return false;
            }

            case RegexProgram.ANC_PREV_MATCH:
                return pos == oldLast;

            case RegexProgram.ANC_WORD_BOUND:
            case RegexProgram.ANC_NON_WORD_BOUND: {
                boolean uni = flag != 0;
                boolean leftWord = false;
                if (pos > startVis) {
                    int cp = codePointBefore(pos, startVis);
                    leftWord = uni ? CharPred.isUnicodeWord(cp) : CharPred.isAsciiWord(cp);
                }
                boolean rightWord = false;
                if (pos < endVis) {
                    int cp = codePointAt(pos, endVis);
                    rightWord = uni ? CharPred.isUnicodeWord(cp) : CharPred.isAsciiWord(cp);
                } else {
                    hitEnd = true;
                    requireEnd = true;
                }
                boolean isBound = leftWord != rightWord;
                return kind == RegexProgram.ANC_WORD_BOUND ? isBound : !isBound;
            }

            default:
                return false;
        }
    }

    /** Advances past one Unicode extended grapheme cluster (UAX #29 core rules). */
    private int advanceGrapheme(int pos, int limit) {
        int cp0 = codePointAt(pos, limit);
        pos += Character.charCount(cp0);
        if (cp0 == '\r') {
            if (pos < limit && text.charAt(pos) == '\n') {
                pos++;
            }
            return pos;
        }
        if (cp0 == '\n' || isGraphemeControl(cp0)) {
            return pos;
        }
        int prev = cp0;
        int riCount = isRegionalIndicator(cp0) ? 1 : 0;
        while (pos < limit) {
            int next = codePointAt(pos, limit);
            if (next == '\r' || next == '\n' || isGraphemeControl(next)) break;
            if (shouldJoinGrapheme(prev, next, riCount)) {
                pos += Character.charCount(next);
                if (isRegionalIndicator(next)) riCount++;
                else riCount = 0;
                prev = next;
            } else {
                break;
            }
        }
        return pos;
    }

    private static boolean isGraphemeControl(int cp) {
        if (cp == 0x200C || cp == 0x200D) return false;
        int t = Character.getType(cp);
        return t == Character.CONTROL || t == Character.LINE_SEPARATOR || t == Character.PARAGRAPH_SEPARATOR
                || (t == Character.FORMAT && cp != 0x00AD);
    }

    private static boolean isRegionalIndicator(int cp) {
        return cp >= 0x1F1E6 && cp <= 0x1F1FF;
    }

    private static boolean isGraphemeExtend(int cp) {
        int t = Character.getType(cp);
        return t == Character.NON_SPACING_MARK || t == Character.ENCLOSING_MARK
                || t == Character.COMBINING_SPACING_MARK
                || cp == 0x200C || cp == 0x200D
                || (cp >= 0xFE00 && cp <= 0xFE0F)
                || (cp >= 0xE0100 && cp <= 0xE01EF);
    }

    private static boolean shouldJoinGrapheme(int prev, int next, int riCount) {
        if (isGraphemeExtend(next)) return true;
        if (prev == 0x200D && isEmojiLike(next)) return true;
        if (isRegionalIndicator(prev) && isRegionalIndicator(next) && (riCount & 1) == 1) return true;
        // Hangul syllable sequences (GB6-GB8)
        int hp = hangulType(prev);
        int hn = hangulType(next);
        if (hp == 1 && (hn == 1 || hn == 2 || hn == 4 || hn == 5)) return true;
        if ((hp == 4 || hp == 2) && (hn == 2 || hn == 3)) return true;
        if ((hp == 5 || hp == 3) && hn == 3) return true;
        return false;
    }

    private static boolean isEmojiLike(int cp) {
        return (cp >= 0x1F000 && cp <= 0x1FAFF) || (cp >= 0x2600 && cp <= 0x27BF);
    }

    /** 0=none, 1=L, 2=V, 3=T, 4=LV, 5=LVT */
    private static int hangulType(int cp) {
        if ((cp >= 0x1100 && cp <= 0x115F) || (cp >= 0xA960 && cp <= 0xA97C)) return 1;
        if ((cp >= 0x1160 && cp <= 0x11A7) || (cp >= 0xD7B0 && cp <= 0xD7C6)) return 2;
        if ((cp >= 0x11A8 && cp <= 0x11FF) || (cp >= 0xD7CB && cp <= 0xD7FB)) return 3;
        if (cp >= 0xAC00 && cp <= 0xD7A3) return ((cp - 0xAC00) % 28 == 0) ? 4 : 5;
        return 0;
    }

    // ---- State & Stack helpers ----

    private void setState(int slot, int val) {
        int old = state[slot];
        if (old == val) return;
        if (undoTop == undoSlot.length) {
            int cap = undoSlot.length * 2;
            undoSlot = grow(undoSlot, cap);
            undoOld = grow(undoOld, cap);
        }
        undoSlot[undoTop] = slot;
        undoOld[undoTop] = old;
        undoTop++;
        state[slot] = val;
    }

    private void unwind(int targetUndoTop) {
        while (undoTop > targetUndoTop) {
            undoTop--;
            int slot = undoSlot[undoTop];
            if (slot >= 0) {
                state[slot] = undoOld[undoTop];
            }
        }
    }

    /** Marks group-slot undo entries since targetUndoTop as committed, except those for outerGroup (1-based, 0 = none). */
    private void commitGroupsExcept(int targetUndoTop, int outerGroup) {
        if (targetUndoTop < 0 || targetUndoTop >= undoTop) return;
        int keepS = outerGroup > 0 ? 2 * (outerGroup - 1) : -1;
        int keepE = outerGroup > 0 ? keepS + 1 : -1;
        for (int i = targetUndoTop; i < undoTop; i++) {
            int slot = undoSlot[i];
            if (slot >= 0 && slot < openOffset && slot != keepS && slot != keepE) {
                undoSlot[i] = -1;
            }
        }
    }

    /** Marks all group-slot undo entries since targetUndoTop as committed so atomic captures persist across backtracking. */
    private void commitGroupsSince(int targetUndoTop) {
        if (targetUndoTop < 0 || targetUndoTop >= undoTop) return;
        for (int i = targetUndoTop; i < undoTop; i++) {
            int slot = undoSlot[i];
            if (slot >= 0 && slot < openOffset) {
                undoSlot[i] = -1;
            }
        }
    }

    /** Unwinds non-group slots back to targetUndoTop while keeping committed group writes. */
    private void commitGroupsAndUnwindOthers(int targetUndoTop) {
        while (undoTop > targetUndoTop) {
            undoTop--;
            int slot = undoSlot[undoTop];
            if (slot >= openOffset) {
                state[slot] = undoOld[undoTop];
            }
        }
    }

    private void pushFrame(int kind, int v1, int v2, int v3, int v4, int v5, int v6) {
        if (frTop == frKind.length) {
            int cap = frKind.length * 2;
            frKind = grow(frKind, cap);
            frUndo = grow(frUndo, cap);
            fr1 = grow(fr1, cap);
            fr2 = grow(fr2, cap);
            fr3 = grow(fr3, cap);
            fr4 = grow(fr4, cap);
            fr5 = grow(fr5, cap);
            fr6 = grow(fr6, cap);
        }
        int i = frTop++;
        frKind[i] = kind;
        frUndo[i] = undoTop;
        fr1[i] = v1;
        fr2[i] = v2;
        fr3[i] = v3;
        fr4[i] = v4;
        fr5[i] = v5;
        fr6[i] = v6;
    }

    private static int[] grow(int[] a, int cap) {
        int[] b = new int[cap];
        System.arraycopy(a, 0, b, 0, a.length);
        return b;
    }
}

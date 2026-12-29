package java.util.regex;

import java.util.Map;

/**
 * Compiled bytecode program for a regular expression, executed iteratively by {@link RegexVm}.
 */
final class RegexProgram {
    // Opcodes
    static final int OP_ACCEPT = 0;
    static final int OP_FAIL = 1;
    static final int OP_CHAR = 2;              // arg1=cp, arg2=caseMode (0=exact, 1=ASCII CI, 2=Unicode CI)
    static final int OP_LITERAL = 3;           // arg1=literalIdx, arg2=caseMode
    static final int OP_PRED = 4;              // arg1=predIdx
    static final int OP_LINEBREAK = 5;         // \R
    static final int OP_GRAPHEME = 6;          // \X
    static final int OP_BACKREF = 7;           // arg1=groupIdx, arg2=caseMode
    static final int OP_ANCHOR = 8;            // arg1=anchorKind, arg2=flag
    static final int OP_GROUP_OPEN = 9;        // arg1=groupIdx
    static final int OP_GROUP_CLOSE = 10;      // arg1=groupIdx
    static final int OP_JMP = 11;              // arg1=targetPc
    static final int OP_SPLIT = 12;            // arg1=firstPc, arg2=secondPc
    static final int OP_ATOMIC_BEGIN = 13;
    static final int OP_ATOMIC_END = 14;
    static final int OP_LOOKAHEAD = 15;        // arg1=subPc, arg2=afterPc, arg3=positive(1/0)
    static final int OP_LOOK_SUCCEED = 16;
    static final int OP_LOOKBEHIND = 17;       // arg1=subPc, arg2=afterPc, arg3=lbIdx
    static final int OP_LOOKBEHIND_CHECK = 18;
    static final int OP_REPEAT_PRED = 19;      // arg1=predIdx, arg2=repIdx (holds min, max, mode)
    static final int OP_LOOP_ENTER = 20;       // arg1=loopIdx, arg2=exitPc, arg3=repIdx
    static final int OP_LOOP_NEXT = 21;        // arg1=loopIdx, arg2=bodyPc, arg3=repIdx

    // Anchor kinds
    static final int ANC_BOL = 0;              // ^ (non-multiline)
    static final int ANC_BOL_ML = 1;           // ^ (multiline), flag=unixLines
    static final int ANC_EOL = 2;              // $ (non-multiline), flag=unixLines
    static final int ANC_EOL_ML = 3;           // $ (multiline), flag=unixLines
    static final int ANC_BEGIN = 4;            // \A
    static final int ANC_END = 5;              // \z
    static final int ANC_END_LF = 6;           // \Z, flag=unixLines
    static final int ANC_PREV_MATCH = 7;       // \G
    static final int ANC_WORD_BOUND = 8;       // \b, flag=unicodeCharClass
    static final int ANC_NON_WORD_BOUND = 9;   // \B, flag=unicodeCharClass

    // Case modes
    static final int CASE_EXACT = 0;
    static final int CASE_ASCII = 1;
    static final int CASE_UNICODE = 2;

    // Quantifier modes
    static final int QUANT_GREEDY = 0;
    static final int QUANT_RELUCTANT = 1;
    static final int QUANT_POSSESSIVE = 2;

    final int[] ops;
    final int[] arg1;
    final int[] arg2;
    final int[] arg3;
    final CharPred[] preds;
    final String[] literals;
    final int[] repMin;
    final int[] repMax;
    final int[] repMode;
    /** >= 0 when body is deterministic (0 = commit all inner groups, g > 0 = commit all except group g); -1 = roll back all groups. */
    final int[] repCommitMode;
    final boolean[] repAtomicBody;
    final int[] lbMin;
    final int[] lbMax;
    final boolean[] lbPositive;
    final int groupCount;
    final int loopCount;
    final Map<String, Integer> namedGroups;
    final int finalFlags;
    /** -1 if unanchored, else ANC_BOL / ANC_BEGIN when the whole pattern can only start there. */
    final int startAnchor;

    RegexProgram(
            int[] ops, int[] arg1, int[] arg2, int[] arg3,
            CharPred[] preds, String[] literals,
            int[] repMin, int[] repMax, int[] repMode, int[] repCommitMode, boolean[] repAtomicBody,
            int[] lbMin, int[] lbMax, boolean[] lbPositive,
            int groupCount, int loopCount,
            Map<String, Integer> namedGroups, int finalFlags, int startAnchor) {
        this.ops = ops;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.arg3 = arg3;
        this.preds = preds;
        this.literals = literals;
        this.repMin = repMin;
        this.repMax = repMax;
        this.repMode = repMode;
        this.repCommitMode = repCommitMode;
        this.repAtomicBody = repAtomicBody;
        this.lbMin = lbMin;
        this.lbMax = lbMax;
        this.lbPositive = lbPositive;
        this.groupCount = groupCount;
        this.loopCount = loopCount;
        this.namedGroups = namedGroups;
        this.finalFlags = finalFlags;
        this.startAnchor = startAnchor;
    }
}

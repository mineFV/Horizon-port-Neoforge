package io.netty.channel;

/** The stand-in for Netty's SimpleChannelInboundHandler, as a type: no network goes through it. */
public abstract class SimpleChannelInboundHandler<I> extends ChannelInboundHandlerAdapter {}

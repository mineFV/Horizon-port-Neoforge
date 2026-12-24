package io.netty.channel;

/** The stand-in for Netty's ChannelInboundHandler, as a type: no network goes through it. */
public interface ChannelInboundHandler extends ChannelHandler {}

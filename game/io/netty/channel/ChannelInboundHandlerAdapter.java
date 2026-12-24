package io.netty.channel;

/** The stand-in for Netty's ChannelInboundHandlerAdapter, as a type: no network goes through it. */
public class ChannelInboundHandlerAdapter extends ChannelHandlerAdapter implements ChannelInboundHandler {}

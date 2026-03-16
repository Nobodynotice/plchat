package com.easychat.websocket.netty;

import com.easychat.entity.config.Appconfig;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class NeeyWebSocketStarter implements Runnable{
    private static final Logger logger = LoggerFactory.getLogger(NeeyWebSocketStarter.class);

    private static EventLoopGroup bossGroup = new NioEventLoopGroup(1);

    private static EventLoopGroup workGroup = new NioEventLoopGroup();

    @org.springframework.beans.factory.annotation.Autowired
    private HandlerWebSocket handlerWebSocket;
    @org.springframework.beans.factory.annotation.Autowired
    private Appconfig appconfig;

    @PreDestroy
    public void close() {
        bossGroup.shutdownGracefully();
        workGroup.shutdownGracefully();
    }

    @Override
    public void run(){
        try{
            if (appconfig == null) {
                logger.error("Appconfig 注入失败（appconfig 为 null）");
            } else {
                logger.info("Appconfig.wsPort = {}", appconfig.getWsPort());
            }
            if (handlerWebSocket == null) {
                logger.error("HandlerWebSocket 注入失败（handlerWebSocket 为 null）");
            }
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap.group(bossGroup, workGroup);
            serverBootstrap.channel(NioServerSocketChannel.class)
                    .handler(new LoggingHandler(LogLevel.DEBUG)).childHandler(new ChannelInitializer() {
                        @Override
                        protected void initChannel(Channel channel) throws Exception {
                            ChannelPipeline pipeline = channel.pipeline();
                            //设置几个重要的处理器
                            //对http协议的支持，使用netty提供的编码器、解码器
                            pipeline.addLast(new HttpServerCodec());
                            //聚合静态 httpRequest/httpContent/lastHttpContent 到fullHttpRequest
                            //保证接收的http请求的完整性
                            pipeline.addLast(new HttpObjectAggregator(64 * 1024));
                            //心跳 long readerIdleTime， long writerIdleTime， long allIdleTime, TimeUnit unit
                            //readerIdleTime 超时时间 即阅读一定时间内未接收到数据视为超时
                            //writerIdleTime 为写超时时间 即写端在一定时间内未想被视为发送消息
                            //allIdleTime 所有类型的超时时间
                            pipeline.addLast(new IdleStateHandler(60,0,0, TimeUnit.SECONDS));
                            //将http协议升级为ws协议，对websocket支持
                            pipeline.addLast(new WebSocketServerProtocolHandler("/ws",null,true,64*1024,true,true,10000L));
                            pipeline.addLast(handlerWebSocket);
                        }
                    });
            Integer cfgPort = (appconfig == null ? null : appconfig.getWsPort());
            int port = (cfgPort == null ? 5051 : cfgPort);
            ChannelFuture channelFuture = serverBootstrap.bind(port).sync();
            logger.info("netty启动成功......端口：{}", port);
            channelFuture.channel().closeFuture().sync();
        }catch (Exception e){
            logger.error("启动netty失败",e);
        }finally {
            bossGroup.shutdownGracefully();
            workGroup.shutdownGracefully();
        }
    }

}

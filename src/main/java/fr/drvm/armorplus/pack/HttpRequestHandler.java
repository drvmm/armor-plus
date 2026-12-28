package fr.drvm.armorplus.pack;

import fr.drvm.armorplus.pack.FileServer.PublishedFile;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.util.concurrent.Future;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.jspecify.annotations.Nullable;

/**
 * Premier maillon de chaque connexion. Une connexion Minecraft le traverse intacte : il se retire dès ses premiers
 * octets. Une requête HTTP reçoit un fichier de {@link FileServer}, puis la connexion est fermée.
 *
 * <p>Aucune confusion possible : « GE » serait un premier paquet numéro 69, alors qu'un client Minecraft commence toujours
 * par le numéro 0.
 */
final class HttpRequestHandler extends ByteToMessageDecoder {

    private static final int MAX_REQUEST_BYTES = 8 * 1024;
    private static final int REQUEST_TIMEOUT_SECONDS = 10;
    private static final int DOWNLOAD_TIMEOUT_SECONDS = 180;
    private static final ByteBuf END_OF_REQUEST =
        Unpooled.unreleasableBuffer(Unpooled.copiedBuffer("\r\n\r\n", StandardCharsets.US_ASCII)).asReadOnly();
    /** Coupe la connexion après 30 s sans paquet Minecraft, ce qui interromprait un téléchargement lent. */
    private static final String MINECRAFT_TIMEOUT_HANDLER = "timeout";

    private final FileServer files;
    private boolean http;
    private boolean answered;
    private @Nullable Future<?> deadline;

    HttpRequestHandler(FileServer files) {
        this.files = files;
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        if (!http) {
            int start = in.readerIndex();
            if (in.getByte(start) != 'G' || in.readableBytes() > 1 && in.getByte(start + 1) != 'E') {
                // Rend au serveur Minecraft les octets déjà reçus.
                ctx.pipeline().remove(this);
                return;
            }
            if (in.readableBytes() == 1 || !beginHttp(ctx)) {
                return;
            }
        }
        if (answered) {
            in.skipBytes(in.readableBytes());
            return;
        }
        int length = ByteBufUtil.indexOf(END_OF_REQUEST.duplicate(), in);
        if (length >= 0) {
            String request = in.toString(StandardCharsets.US_ASCII);
            in.skipBytes(in.readableBytes());
            answer(ctx, request.substring(0, request.indexOf("\r\n")));
        } else if (in.readableBytes() > MAX_REQUEST_BYTES) {
            ctx.close();
        }
    }

    private boolean beginHttp(ChannelHandlerContext ctx) {
        http = true;
        InetAddress address = ((InetSocketAddress) ctx.channel().remoteAddress()).getAddress();
        if (!files.beginDownload(address)) {
            answered = true;
            ctx.close();
            return false;
        }
        ctx.channel().closeFuture().addListener(closed -> files.endDownload(address));
        if (ctx.pipeline().get(MINECRAFT_TIMEOUT_HANDLER) != null) {
            ctx.pipeline().remove(MINECRAFT_TIMEOUT_HANDLER);
        }
        closeAfter(ctx, REQUEST_TIMEOUT_SECONDS);
        return true;
    }

    private void answer(ChannelHandlerContext ctx, String requestLine) {
        answered = true;
        closeAfter(ctx, DOWNLOAD_TIMEOUT_SECONDS);
        String[] parts = requestLine.split(" ");
        PublishedFile file = parts.length == 3 && parts[0].equals("GET") ? files.find(parts[1]) : null;
        ByteBuf body = file == null ? Unpooled.EMPTY_BUFFER : file.body();
        String head = "HTTP/1.1 " + (file == null ? "404 Not Found" : "200 OK") + "\r\n"
            + "Content-Type: " + (file == null ? "text/plain" : file.contentType()) + "\r\n"
            + "Content-Length: " + body.readableBytes() + "\r\n"
            + "X-Content-Type-Options: nosniff\r\n"
            + "Connection: close\r\n\r\n";
        ctx.write(Unpooled.copiedBuffer(head, StandardCharsets.US_ASCII));
        ctx.writeAndFlush(body).addListener(ChannelFutureListener.CLOSE);
    }

    private void closeAfter(ChannelHandlerContext ctx, int seconds) {
        if (deadline != null) {
            deadline.cancel(false);
        }
        deadline = ctx.executor().schedule(() -> {
            ctx.close();
        }, seconds, TimeUnit.SECONDS);
        ctx.channel().closeFuture().addListener(closed -> deadline.cancel(false));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        if (http) {
            ctx.close();
        } else {
            ctx.fireExceptionCaught(cause);
        }
    }
}

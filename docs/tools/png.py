"""Lecture et écriture de PNG avec la seule bibliothèque standard. Une image est une liste de lignes de pixels RGBA."""
import struct
import zlib

SIGNATURE = b"\x89PNG\r\n\x1a\n"
CHANNELS = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}


def read(path):
    data = path.read_bytes()
    if not data.startswith(SIGNATURE):
        raise ValueError(f"{path} n'est pas un PNG")
    chunks, position = {}, len(SIGNATURE)
    while position < len(data):
        length, kind = struct.unpack(">I4s", data[position:position + 8])
        chunks[kind] = chunks.get(kind, b"") + data[position + 8:position + 8 + length]
        position += 12 + length
    width, height, depth, color, _, _, interlace = struct.unpack(">IIBBBBB", chunks[b"IHDR"])
    if interlace or depth == 16:
        raise ValueError(f"{path} : format PNG non géré")
    bits = depth * CHANNELS[color]
    stride, step = (width * bits + 7) // 8, max(1, bits // 8)
    raw, previous, image = zlib.decompress(chunks[b"IDAT"]), bytearray(stride), []
    for y in range(height):
        start = y * (stride + 1)
        row = _unfilter(raw[start], bytearray(raw[start + 1:start + 1 + stride]), previous, step)
        image.append(_pixels(row, width, depth, color, chunks))
        previous = row
    return image


def _unfilter(kind, row, previous, step):
    for i in range(len(row)):
        left = row[i - step] if i >= step else 0
        up = previous[i]
        corner = previous[i - step] if i >= step else 0
        if kind == 1:
            row[i] = (row[i] + left) & 255
        elif kind == 2:
            row[i] = (row[i] + up) & 255
        elif kind == 3:
            row[i] = (row[i] + (left + up) // 2) & 255
        elif kind == 4:
            guess = left + up - corner
            distances = (abs(guess - left), abs(guess - up), abs(guess - corner))
            row[i] = (row[i] + (left, up, corner)[distances.index(min(distances))]) & 255
    return row


def _pixels(row, width, depth, color, chunks):
    if depth < 8:
        mask = (1 << depth) - 1
        row = [(row[x * depth // 8] >> (8 - depth - x * depth % 8)) & mask for x in range(width)]
    transparency = chunks.get(b"tRNS", b"")
    if color == 3:
        palette = chunks[b"PLTE"]
        return [(*palette[i * 3:i * 3 + 3], transparency[i] if i < len(transparency) else 255) for i in row]
    if color == 0:
        scale = 255 // ((1 << depth) - 1)
        clear = struct.unpack(">H", transparency)[0] if transparency else None
        return [(v * scale, v * scale, v * scale, 0 if v == clear else 255) for v in row]
    if color == 4:
        return [(row[i], row[i], row[i], row[i + 1]) for i in range(0, width * 2, 2)]
    if color == 2:
        return [(*row[i:i + 3], 255) for i in range(0, width * 3, 3)]
    return [tuple(row[i:i + 4]) for i in range(0, width * 4, 4)]


def write(path, image):
    """Écrit en palette (bien plus léger) jusqu'à 256 couleurs, sinon en RGBA."""
    colors = sorted({pixel for row in image for pixel in row}, key=lambda pixel: pixel[3])
    if len(colors) <= 256:
        index = {pixel: i for i, pixel in enumerate(colors)}
        header = struct.pack(">IIBBBBB", len(image[0]), len(image), 8, 3, 0, 0, 0)
        palette = _chunk(b"PLTE", bytes(v for pixel in colors for v in pixel[:3]))
        palette += _chunk(b"tRNS", bytes(pixel[3] for pixel in colors if pixel[3] < 255) or b"\xff")
        rows = b"".join(b"\0" + bytes(index[pixel] for pixel in row) for row in image)
    else:
        header, palette = struct.pack(">IIBBBBB", len(image[0]), len(image), 8, 6, 0, 0, 0), b""
        rows = b"".join(b"\0" + bytes(v for pixel in row for v in pixel) for row in image)
    path.write_bytes(SIGNATURE + _chunk(b"IHDR", header) + palette + _chunk(b"IDAT", zlib.compress(rows, 9))
                     + _chunk(b"IEND", b""))


def _chunk(kind, data):
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

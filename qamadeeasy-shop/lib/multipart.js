// Minimal multipart/form-data parser (enough for file uploads in practice tests).
'use strict';
function parseMultipart(buf, contentType) {
  const m = /boundary=(?:"([^"]+)"|([^;]+))/i.exec(contentType || '');
  if (!m) return [];
  const boundary = Buffer.from('--' + (m[1] || m[2]).trim());
  const parts = []; let pos = buf.indexOf(boundary);
  while (pos !== -1) {
    const start = pos + boundary.length;
    if (buf.slice(start, start + 2).toString() === '--') break;
    const next = buf.indexOf(boundary, start); if (next === -1) break;
    const part = buf.slice(start + 2, next - 2); // skip CRLF after boundary, and CRLF before next
    const headEnd = part.indexOf('\r\n\r\n');
    if (headEnd !== -1) {
      const head = part.slice(0, headEnd).toString('utf8'); const data = part.slice(headEnd + 4);
      const name = /name="([^"]*)"/i.exec(head); const filename = /filename="([^"]*)"/i.exec(head); const type = /content-type:\s*([^\r\n]+)/i.exec(head);
      parts.push({ name: name ? name[1] : null, filename: filename && filename[1] ? filename[1] : null, type: type ? type[1].trim().toLowerCase() : 'text/plain', data });
    }
    pos = next;
  }
  return parts;
}
module.exports = { parseMultipart };

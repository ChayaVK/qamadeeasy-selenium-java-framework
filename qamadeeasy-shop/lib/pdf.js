// Tiny PDF writer (text only), so the shop needs no packages.
'use strict';
function esc(s) { return String(s).replace(/[\\()]/g, (c) => '\\' + c).replace(/[^\x20-\x7e]/g, '?'); }
function buildPdf(lines) {
  // lines: [{ text, x, y, size, bold }]
  let content = '';
  for (const l of lines) content += `BT /${l.bold ? 'F2' : 'F1'} ${l.size || 11} Tf ${l.x} ${l.y} Td (${esc(l.text)}) Tj ET\n`;
  const objs = [
    '<< /Type /Catalog /Pages 2 0 R >>',
    '<< /Type /Pages /Kids [3 0 R] /Count 1 >>',
    '<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>',
    '<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>',
    '<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>',
    `<< /Length ${Buffer.byteLength(content)} >>\nstream\n${content}endstream`,
  ];
  let out = '%PDF-1.4\n'; const offsets = [];
  objs.forEach((o, i) => { offsets.push(Buffer.byteLength(out)); out += `${i + 1} 0 obj\n${o}\nendobj\n`; });
  const xref = Buffer.byteLength(out);
  out += `xref\n0 ${objs.length + 1}\n0000000000 65535 f \n` + offsets.map((n) => String(n).padStart(10, '0') + ' 00000 n \n').join('');
  out += `trailer\n<< /Size ${objs.length + 1} /Root 1 0 R >>\nstartxref\n${xref}\n%%EOF\n`;
  return Buffer.from(out, 'latin1');
}
const rs = (n) => 'Rs. ' + n.toLocaleString('en-IN');
function invoicePdf(o) {
  const L = []; let y = 790;
  L.push({ text: 'QAMadeEasy Shop', x: 50, y, size: 20, bold: true });
  L.push({ text: 'INVOICE', x: 430, y, size: 14, bold: true }); y -= 30;
  L.push({ text: `Invoice for order #${o.id}`, x: 50, y, size: 12, bold: true });
  L.push({ text: `Date: ${o.createdAt.slice(0, 10)}`, x: 430, y }); y -= 20;
  L.push({ text: `Ship to: ${o.address.fullName}, ${o.address.line1}, ${o.address.city} - ${o.address.pincode}`, x: 50, y }); y -= 16;
  L.push({ text: `Phone: ${o.address.phone}    Payment: ${o.payment.toUpperCase()}    Status: ${o.status}`, x: 50, y }); y -= 34;
  L.push({ text: 'Item', x: 50, y, bold: true }); L.push({ text: 'Qty', x: 340, y, bold: true }); L.push({ text: 'Price', x: 390, y, bold: true }); L.push({ text: 'Total', x: 480, y, bold: true }); y -= 20;
  for (const i of o.items) {
    L.push({ text: i.name, x: 50, y }); L.push({ text: String(i.qty), x: 340, y }); L.push({ text: rs(i.price), x: 390, y }); L.push({ text: rs(i.lineTotal), x: 480, y }); y -= 18;
  }
  y -= 14;
  const row = (label, val, bold) => { L.push({ text: label, x: 390, y, bold }); L.push({ text: val, x: 480, y, bold }); y -= 18; };
  row('Subtotal', rs(o.subtotal)); if (o.discount) row(`Discount (${o.coupon})`, '- ' + rs(o.discount)); row('Shipping', o.shipping ? rs(o.shipping) : 'Free'); row('Total', rs(o.total), true);
  L.push({ text: 'This is a practice invoice from QAMadeEasy Shop. No payment was taken.', x: 50, y: 60, size: 9 });
  return buildPdf(L);
}
function samplePdf() {
  return buildPdf([{ text: 'QAMadeEasy Shop - sample PDF', x: 50, y: 790, size: 18, bold: true },
    { text: 'Use this file to practise download tests in Playwright.', x: 50, y: 760 }]);
}
module.exports = { invoicePdf, samplePdf, buildPdf };

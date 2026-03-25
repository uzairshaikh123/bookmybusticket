package com.bookmybus.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.Color;
import java.io.OutputStream;
import java.util.Map;

/** Renders a compact A5 landscape PDF e-ticket (OpenPDF) with route table and Code128 barcode. */
public class PdfUtil {
  public static void ticket(HttpServletResponse res, Map<String, String> d) {
    try {
      res.setContentType("application/pdf");
      res.setHeader("Content-Disposition", "attachment; filename=ticket-" + d.get("id") + ".pdf");
      OutputStream out = res.getOutputStream();
      Document doc = new Document(PageSize.A5.rotate());
      PdfWriter writer = PdfWriter.getInstance(doc, out);
      doc.open();
      String id = d.get("id"); String from = d.get("from"); String to = d.get("to");
      String date = d.get("date");       // DAO exposes dep_time/arr_time; older rows may only have legacy "time" for departure.
      String dep = d.get("dep_time") != null ? d.get("dep_time") : d.get("time");
      String arr = d.get("arr_time") != null ? d.get("arr_time") : dep;
      String amt = d.get("amt") != null ? d.get("amt") : d.get("amount");
      Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
      Font norm = FontFactory.getFont(FontFactory.HELVETICA, 10);
      Font small = FontFactory.getFont(FontFactory.HELVETICA, 9);
      Paragraph p = new Paragraph("bookmybusticket E-Ticket", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
      p.setAlignment(Element.ALIGN_CENTER); p.setSpacingAfter(4); doc.add(p);
      p = new Paragraph("ID: " + id + "  |  " + date, small); p.setAlignment(Element.ALIGN_CENTER); p.setSpacingAfter(16); doc.add(p);
      PdfPTable route = new PdfPTable(3); route.setWidthPercentage(100); route.setSpacingBefore(8); route.setSpacingAfter(8);
      route.setWidths(new float[]{1, 2, 1}); route.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
      PdfPCell c1 = new PdfPCell(new Phrase(from + "\nDeparture " + dep, norm)); c1.setHorizontalAlignment(Element.ALIGN_LEFT); c1.setBorder(PdfPCell.NO_BORDER); route.addCell(c1);
      PdfPCell c2 = new PdfPCell(); c2.setBorder(PdfPCell.NO_BORDER); c2.setHorizontalAlignment(Element.ALIGN_CENTER);
      c2.addElement(new Paragraph("— — — — —", new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(185, 28, 28)))); route.addCell(c2);
      PdfPCell c3 = new PdfPCell(new Phrase(to + "\nArrival " + arr, norm)); c3.setHorizontalAlignment(Element.ALIGN_RIGHT); c3.setBorder(PdfPCell.NO_BORDER); route.addCell(c3);
      doc.add(route);
      PdfPTable info = new PdfPTable(4); info.setWidthPercentage(100); info.setSpacingBefore(12);
      info.setWidths(new float[]{1, 1, 1, 1}); info.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
      info.addCell(cell("Route", d.get("bus"), small)); info.addCell(cell("Passenger", d.get("name"), small));
      info.addCell(cell("Seats", d.get("seats"), small)); info.addCell(cell("Total", "₹" + amt, bold));
      doc.add(info);
      doc.add(new Paragraph(" "));
      String f3 = (from != null && from.length() >= 3) ? from.substring(0, 3) : (from != null ? from : "XXX");
      String t3 = (to != null && to.length() >= 3) ? to.substring(0, 3) : (to != null ? to : "XXX");
      Barcode128 bc = new Barcode128(); bc.setCode("BM" + id + "-" + f3 + "-" + t3);
      bc.setBarHeight(40); bc.setSize(10);
      Image img = bc.createImageWithBarcode(writer.getDirectContent(), Color.BLACK, Color.BLACK);
      img.setAlignment(Element.ALIGN_CENTER); img.scalePercent(120); doc.add(img);
      doc.close();
    } catch (Exception e) { throw new RuntimeException(e); }
  }
  private static PdfPCell cell(String label, String val, Font f) {
    PdfPCell c = new PdfPCell(new Phrase(label + ": " + val, f)); c.setBorder(PdfPCell.NO_BORDER); return c;
  }
}

/*
 * Server-side PDF ticket download for confirmed bookings; maps flexible DAO keys to layout fields.
 * Uses OpenPDF (com.lowagie) for wide compatibility with Jakarta servlet responses.
 */

package com.todayholding.sirh.service;


import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.todayholding.sirh.model.Payroll;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;

@Service
public class PdfGeneratorService {
    public byte[] generatePayrollPdf(Payroll payroll) throws DocumentException {
        Document document = new Document();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, baos);
        document.open();

        // Ajouter le titre
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("BULLETIN DE PAIE", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Ajouter les informations de l'employé
        document.add(new Paragraph("\n"));
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 12);
        document.add(new Paragraph("Employé: " + payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName(), normalFont));
        document.add(new Paragraph("Matricule: " + payroll.getEmployee().getMatricule(), normalFont));
        document.add(new Paragraph("Poste: " + payroll.getEmployee().getPosition(), normalFont));
        document.add(new Paragraph("Service: " + payroll.getEmployee().getService(), normalFont));
        document.add(new Paragraph("Mois: " + payroll.getMonth(), normalFont));
        document.add(new Paragraph("Date de génération: " + payroll.getGeneratedAt(), normalFont));

        // Ajouter un tableau pour les détails de la paie
        document.add(new Paragraph("\n"));
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{70, 30});

        // En-têtes du tableau
        PdfPCell headerCell = new PdfPCell(new Phrase("Description", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        headerCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(headerCell);

        headerCell = new PdfPCell(new Phrase("Montant (XAF)", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        headerCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(headerCell);

        // Lignes du tableau
        table.addCell("Salaire brut");
        table.addCell(String.format("%,.2f", payroll.getGrossSalary()));

        table.addCell("Retenues");
        table.addCell(String.format("%,.2f", payroll.getDeductions()));

        table.addCell("Impôts");
        table.addCell(String.format("%,.2f", payroll.getTaxes()));

        table.addCell("Salaire net");
        PdfPCell netSalaryCell = new PdfPCell(new Phrase(String.format("%,.2f", payroll.getNetSalary()), new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        netSalaryCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(netSalaryCell);

        document.add(table);

        document.close();
        return baos.toByteArray();
    }
}

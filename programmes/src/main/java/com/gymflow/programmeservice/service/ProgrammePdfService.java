package com.gymflow.programmeservice.service;

import com.gymflow.programmeservice.dto.AvancementResponse;
import com.gymflow.programmeservice.dto.ExerciceResponse;
import com.gymflow.programmeservice.dto.ProgrammeResponse;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

/** Genere le PDF d'un programme : informations, exercices et avancement. */
@Service
public class ProgrammePdfService {

    private static final Color ORANGE = new Color(232, 93, 4);
    private static final Color GRIS_CLAIR = new Color(240, 240, 240);

    private final ProgrammeService programmeService;

    public ProgrammePdfService(ProgrammeService programmeService) {
        this.programmeService = programmeService;
    }

    public byte[] export(Long programmeId) {
        ProgrammeResponse p = programmeService.findById(programmeId);          // 404 si absent
        AvancementResponse avancement = programmeService.getAvancement(programmeId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        PdfWriter.getInstance(document, out);
        document.open();

        Font titreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, ORANGE);
        Font sousTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 11);
        Font entete = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        Font cellule = FontFactory.getFont(FontFactory.HELVETICA, 10);

        document.add(new Paragraph("GymFlow - Programme d'entrainement", titreFont));
        document.add(new Paragraph(p.titre(), sousTitre));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Objectif : " + p.objectif(), normal));
        document.add(new Paragraph("Niveau : " + p.niveau(), normal));
        document.add(new Paragraph("Duree : " + p.dureeSemaines() + " semaine(s)", normal));
        document.add(new Paragraph("Coach : " + p.coachId(), normal));
        document.add(new Paragraph("Membre : " + (p.membreId() != null ? p.membreId() : "non affecte"), normal));
        document.add(new Paragraph("Avancement : " + avancement.seancesRealisees() + " / "
                + avancement.seancesPrevues() + " seances (" + avancement.pourcentage() + " %)", normal));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Exercices", sousTitre));
        document.add(Chunk.NEWLINE);

        if (p.exercices().isEmpty()) {
            document.add(new Paragraph("Aucun exercice dans ce programme.", normal));
        } else {
            PdfPTable table = new PdfPTable(new float[]{3.5f, 2.5f, 1.2f, 1.2f, 1.4f, 2f});
            table.setWidthPercentage(100);
            for (String h : new String[]{"Exercice", "Muscle", "Series", "Reps", "Repos (s)", "Equipement"}) {
                PdfPCell c = new PdfPCell(new Phrase(h, entete));
                c.setBackgroundColor(ORANGE);
                c.setPadding(5);
                table.addCell(c);
            }
            boolean pair = false;
            for (ExerciceResponse e : p.exercices()) {
                String equipement = e.equipementId() == null ? "-" : "#" + e.equipementId() + " " + e.etatEquipement();
                for (String v : new String[]{e.nom(), e.muscleCible(), String.valueOf(e.series()),
                        String.valueOf(e.repetitions()), String.valueOf(e.tempsReposSecondes()), equipement}) {
                    PdfPCell c = new PdfPCell(new Phrase(v, cellule));
                    c.setPadding(4);
                    if (pair) {
                        c.setBackgroundColor(GRIS_CLAIR);
                    }
                    table.addCell(c);
                }
                pair = !pair;
            }
            document.add(table);
        }

        document.close();
        return out.toByteArray();
    }
}

package com.jobboard.nutrition.service;

import com.jobboard.nutrition.entity.PlanAlimentaire;
import com.jobboard.nutrition.entity.Repas;
import com.jobboard.nutrition.exception.ResourceNotFoundException;
import com.jobboard.nutrition.repository.RepasRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PlanPdfService {
    private final PlanService planService;
    private final RepasRepository repasRepository;

    public PlanPdfService(PlanService planService, RepasRepository repasRepository) {
        this.planService = planService;
        this.repasRepository = repasRepository;
    }

    public byte[] generer(Long id) {
        PlanAlimentaire plan = planService.getPlan(id);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, output);
            document.open();
            document.add(new Paragraph("Plan alimentaire : " + plan.getTitre()));
            document.add(new Paragraph("Objectif : " + plan.getObjectif()));
            document.add(new Paragraph("Calories par jour : " + plan.getCaloriesParJour()));
            document.add(new Paragraph("Durée (jours) : " + plan.getDuree()));
            document.add(new Paragraph("Coach : " + (plan.getCoachId() == null ? "anonymisé" : plan.getCoachId())));
            document.add(new Paragraph("Membre : " + (plan.getMembreId() == null ? "non affecté" : plan.getMembreId())));
            document.add(new Paragraph("Repas :"));
            for (Repas repas : repasRepository.findByPlanId(id)) {
                document.add(new Paragraph("- " + repas.getType() + " : " + repas.getDescription()
                        + " (" + repas.getCalories() + " kcal, " + repas.getProteines() + " g protéines)"));
            }
        } catch (com.lowagie.text.DocumentException exception) {
            throw new IllegalStateException("Impossible de générer le PDF du plan.", exception);
        } finally {
            document.close();
        }
        if (output.size() == 0) {
            throw new ResourceNotFoundException("Le PDF du plan " + id + " est vide.");
        }
        return output.toByteArray();
    }
}

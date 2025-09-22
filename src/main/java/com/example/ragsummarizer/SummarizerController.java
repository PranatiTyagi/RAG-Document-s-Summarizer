package com.example.ragsummarizer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
public class SummarizerController {

    @Autowired
    private SummarizationService summarizationService;

    @GetMapping("/")
    public String index() {
        return "upload";
    }

    @PostMapping("/summarize")
    public String summarize(@RequestParam("files") List<MultipartFile> files, Model model) {
        try {
            String summary = summarizationService.summarizeDocuments(files);
            model.addAttribute("summary", summary);
        } catch (Exception e) {
            model.addAttribute("error", "Error processing documents: " + e.getMessage());
        }
        return "result";
    }
}

package com.olxscraper;

import com.olxscraper.model.CV;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class CVService {
    @Autowired
    private GmailService gmailService;

    public List<CV> getAllCVs() throws Exception {
        return gmailService.processEmailsAndExtractCVs();
    }

}

package com.olxscraper;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.*;
import com.olxscraper.model.CV;
import com.olxscraper.model.Email;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.json.JSONObject;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.stereotype.Service;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.google.gson.Gson;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.util.EntityUtils;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.message.BasicNameValuePair;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.*;
import java.lang.Thread;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GmailService {
    private static final String APPLICATION_NAME = "olxscraper";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String TOKENS_DIRECTORY_PATH = "token";

    private static final List<String> SCOPES = Collections.singletonList(GmailScopes.GMAIL_READONLY);
    private static final String CREDENTIALS_FILE_PATH = "C:\\Users\\tomas\\Downloads\\olxscraper\\olxscraper\\olxscraper\\src\\main\\resources\\credentials\\credentials.json";

    /**
     * cria credenciais autorizadas para acessar a API do Gmail.
     */
    private static Credential getCredentials(final com.google.api.client.http.HttpTransport httpTransport) throws Exception {
        // carrega o arquivo de credenciais
        FileReader credentialsReader = new FileReader(CREDENTIALS_FILE_PATH);
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, credentialsReader);

        // configura o fluxo de autenticação
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                httpTransport, JSON_FACTORY, clientSecrets, SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(new File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline")
                .build();

        return new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");
    }

    /**
     * recupera o número de emails recebidos da conta Gmail.
     */
    public static int getNumberOfEmails() throws Exception {
        final com.google.api.client.http.HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        Credential credentials = getCredentials(httpTransport);

        // conexão com o Gmail
        Gmail service = new Gmail.Builder(httpTransport, JSON_FACTORY, credentials)
                .setApplicationName(APPLICATION_NAME)
                .build();

        int totalEmails = 0;
        String pageToken = null;

        do {
            // recupera as mensagens na caixa de entrada com paginação
            ListMessagesResponse messagesResponse = service.users().messages().list("me").setPageToken(pageToken).execute();
            List<Message> messages = messagesResponse.getMessages();

            // conta as mensagens nesta página
            if (messages != null) {
                totalEmails += messages.size();
            }

            // recupera o próximo token de página (se houver)
            pageToken = messagesResponse.getNextPageToken();

        } while (pageToken != null); // continua enquanto houver mais páginas de emails

        // retorna o número total de emails
        return totalEmails;
    }

    /**
     * recupera os detalhes de todos os emails da conta Gmail.
     */
    public static List<Email> getEmails() throws Exception {
        final com.google.api.client.http.HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        Credential credentials = getCredentials(httpTransport);

        // conexão com o Gmail
        Gmail service = new Gmail.Builder(httpTransport, JSON_FACTORY, credentials)
                .setApplicationName(APPLICATION_NAME)
                .build();

        List<Email> emailList = new ArrayList<>();
        String pageToken = null;

        do {
            // recupera as mensagens na caixa de entrada com paginação
            ListMessagesResponse messagesResponse = service.users().messages().list("me").setPageToken(pageToken).execute();
            List<Message> messages = messagesResponse.getMessages();

            // processa as mensagens
            if (messages != null) {
                for (Message message : messages) {
                    // recupera detalhes de cada mensagem
                    Message msg = service.users().messages().get("me", message.getId()).setFormat("full").execute();
                    String sender = "", recipient = "", subject = "", link = "";
                    String status = "não processado"; // Inicializa o campo 'status' com o valor 'não processado'

                    // formata a data de recebimento
                    String receivedDate = formatTimestamp(msg.getInternalDate());

                    // busca os cabeçalhos da mensagem
                    for (MessagePartHeader header : msg.getPayload().getHeaders()) {
                        if ("From".equals(header.getName())) {
                            sender = header.getValue();
                        } else if ("To".equals(header.getName())) {
                            recipient = header.getValue();
                        } else if ("Subject".equals(header.getName())) {
                            subject = header.getValue();
                        }
                    }

                    // extração do conteúdo do corpo do email para encontrar o link do botão
                    if (msg.getPayload().getParts() != null) {
                        for (MessagePart part : msg.getPayload().getParts()) {
                            if ("text/html".equals(part.getMimeType())) {
                                String body = new String(part.getBody().decodeData());
                                if (sender.contains("noreply@olx.pt")) {
                                    link = extractButtonLink(body); // Extrai o link do botão
                                }
                            }
                        }
                    }

                    // cria o objeto Email com os 7 campos
                    emailList.add(new Email(message.getId(), sender, recipient, receivedDate, subject, link, status));
                }
            }

            // recupera o próximo token de página (se houver)
            pageToken = messagesResponse.getNextPageToken();

        } while (pageToken != null); // Continua enquanto houver mais páginas de emails

        // retorna a lista de emails
        return emailList;
    }

    /**
     * formata o timestamp do Gmail no formato dd/MM/yyyy HH:mm.
     */
    private static String formatTimestamp(Long timestamp) {
        return Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault()) // define o fuso horário
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    /**
     * extrai o link do botão do corpo do email.
     */
    private static String extractButtonLink(String body) {
        // usa uma expressão regular para capturar links associados a botões
        Pattern pattern = Pattern.compile("<a [^>]*href=\"(https?://[^\"]+)\"[^>]*>(.*?)</a>");
        Matcher matcher = pattern.matcher(body);

        while (matcher.find()) {
            String link = matcher.group(1); // captura o link do atributo href
            String buttonText = matcher.group(2); // captura o texto do botão

            // verifica se o texto indica um botão relevante (ajustar conforme necessário)
            if (buttonText.toLowerCase().contains("ver") || buttonText.toLowerCase().contains("acessar")) {
                return link;
            }
        }

        return ""; // retorna vazio se nenhum link de botão for encontrado
    }

    public CV extractCVFromOLX(String link, String recipientEmail) {
        ChromeOptions options = new ChromeOptions();
        String downloadDir = "C:\\Users\\tomas\\Downloads\\CVs";

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir);
        prefs.put("download.prompt_for_download", false); // Disable download prompt
        prefs.put("plugins.always_open_pdf_externally", true); // Avoid previewing PDFs in the browser

        options.setExperimentalOption("prefs", prefs);

        options.addArguments("--start-maximized");
        options.addArguments("--disable-blink-features=AutomationControlled");
        WebDriverManager.chromedriver().setup();
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\tomas\\Downloads\\olxscraper\\olxscraper\\olxscraper\\src\\main\\resources\\drivers\\chromedriver.exe");
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        CV cv = new CV();

        try {
            // Acessar página de login
            driver.get(link);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            // Aceitar o pop-up
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("onetrust-banner-sdk")));
            WebElement acceptButton = driver.findElement(By.id("onetrust-accept-btn-handler"));
            acceptButton.click();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("button[data-testid='accept-button']")));

            // Login via Google
            WebElement googleLoginButton = driver.findElement(By.cssSelector("button[data-testid='google-button']"));
            googleLoginButton.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId")));
            WebElement emailField = driver.findElement(By.id("identifierId"));
            emailField.sendKeys(recipientEmail);
            driver.findElement(By.id("identifierNext")).click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd")));
            WebElement passwordField = driver.findElement(By.name("Passwd"));
            passwordField.sendKeys("tc.recrutamento");
            driver.findElement(By.id("passwordNext")).click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div[data-testid='employer-panel-sub-route']")));

            // Iterar sobre todos os botões para abrir os painéis
            List<WebElement> panelButtons = driver.findElements(By.className("css-hvhmeu"));

            for (int i = 0; i < panelButtons.size(); i++) {
                try {
                    // Refresh the list of buttons at each iteration
                    panelButtons = driver.findElements(By.className("css-hvhmeu"));

                    // Click the current button
                    WebElement openPanelButton = panelButtons.get(i);
                    openPanelButton.click();

                    // Extração de informações do painel
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("css-fs37ba"))); // Painel carregado

                    // Verificar e extrair número de telefone
                    WebElement revealPhoneButton = driver.findElement(By.className("css-os921l"));
                    revealPhoneButton.click();
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("css-9pgvpt")));
                    WebElement phoneElement = driver.findElement(By.className("css-9pgvpt"));

                    WebElement candidateName = driver.findElement(By.className("css-yp7umd"));
                    WebElement sentDate = driver.findElement(By.className("css-1nddqyo"));
                    WebElement jobTitle = driver.findElement(By.className("css-1sz4w85"));
                    WebElement zoneCandidate = driver.findElement(By.className("css-ye8os9"));
                    WebElement candidateEmail = driver.findElement(By.className("css-y57p4w"));

                    // Download do CV
                    String cvLink;
                    try {
                        WebElement downloadElement = wait.until(ExpectedConditions.elementToBeClickable(By.className("css-1ve1dgg")));
                        cvLink = downloadElement.getAttribute("href");

                        // Iniciar download
                        String[] filesBefore = new File(downloadDir).list();
                        downloadElement.click();
                        String downloadedFileName = waitForNewFile(filesBefore, downloadDir);
                        if (downloadedFileName == null) {
                            System.out.println("CV download failed.");
                            cvLink = "NÃO MANDOU CV";
                        }
                    } catch (NoSuchElementException e) {
                        cvLink = "NÃO MANDOU CV";
                    }

                    // Enviar dados para o endpoint
                    sendCVDataToAPI(cv.getCandidateName(), cv.getCandidateEmail(), cv.getPhoneNumber(), cv.getJobTitle(), cv.getZoneCandidate());

                    // Preencher CV
                    cv.setCandidateName(candidateName.getText());
                    cv.setSentDate(sentDate.getText());
                    cv.setCandidateEmail(candidateEmail.getText());
                    cv.setPhoneNumber(phoneElement.getText());
                    cv.setJobTitle(jobTitle.getText());
                    cv.setZoneCandidate(zoneCandidate.getText());
                    cv.setLink(cvLink);
                    cv.setProcessed(true);


                } catch (Exception e) {
                    System.out.println("Erro ao processar painel: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }

        return cv;
    }

    // Método auxiliar para aguardar novo arquivo no diretório
    private String waitForNewFile(String[] filesBefore, String downloadDir) throws InterruptedException {
        File downloadFolder = new File(downloadDir);
        int retries = 30; // 30 segundos de espera
        while (retries > 0) {
            String[] filesAfter = downloadFolder.list();
            String newFile = Arrays.stream(filesAfter)
                    .filter(file -> !Arrays.asList(filesBefore).contains(file))
                    .findFirst()
                    .orElse(null);
            if (newFile != null) {
                return newFile;
            }
            Thread.sleep(1000); // Espera de 1 segundo
            retries--;
        }
        return null;
    }


    public List<CV> processEmailsAndExtractCVs() throws Exception {
        List<Email> emails = getEmails();
        List<CV> cvList = new ArrayList<>();

        for (Email email : emails) {
            if (email.getSender().contains("noreply@olx.pt")) {
                CV cv = extractCVFromOLX(email.getLink(), email.getRecipient());
                if (cv != null) {
                    cvList.add(cv);
                }
            }
        }

        return cvList;
    }

    public void sendCVDataToAPI(String name, String email, String phoneNumber, String advertise, String candidateZone) {
        try {
            // URL do endpoint
            URL url = new URL("https://main.tcsales.pt/api/cv/lead");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // Configuração da requisição HTTP
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; utf-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);

            // Verifique e remova espaços do número de telefone
            phoneNumber = phoneNumber.replaceAll("\\s", "");

            // Adicionar o prefixo +351 se não estiver presente
            if (!phoneNumber.startsWith("351")) {
                    phoneNumber = "351" + phoneNumber;  // Caso contrário, adiciona 351
            }

            // Formatar a data no formato ANO-MÊS-DIA
            String sentAt = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // Criar o JSON com os dados
            JSONObject jsonInput = new JSONObject();
            jsonInput.put("name", name);
            jsonInput.put("email", email);
            jsonInput.put("sent_at", sentAt);
            jsonInput.put("phone_number", phoneNumber);
            jsonInput.put("advertise", advertise);
            jsonInput.put("candidate_zone", candidateZone);

            // Enviar os dados na requisição
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInput.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Verificar a resposta do servidor
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                System.out.println("Dados enviados com sucesso!");
            } else {
                System.out.println("Erro ao enviar dados. Código da resposta: " + responseCode);

                BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"));
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                System.out.println("Resposta completa da API: " + response);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

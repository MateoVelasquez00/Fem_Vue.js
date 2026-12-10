package co.edu.sena.cimm.backend.java.servicio;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TwilioWhatsAppService {

    private static final String ACCOUNT_SID;
    private static final String AUTH_TOKEN;
    private static final String WHATSAPP_FROM;
    private static final String CONTENT_SID = "HXb5b62575e6e4ff6129ad7c8efe1f983e";

    static {
        Properties props = new Properties();
        try (InputStream in = TwilioWhatsAppService.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignored) {
        }
        ACCOUNT_SID = System.getenv().getOrDefault("TWILIO_ACCOUNT_SID",
                props.getProperty("twilio.account.sid", "")).trim();
        AUTH_TOKEN = System.getenv().getOrDefault("TWILIO_AUTH_TOKEN",
                props.getProperty("twilio.auth.token", "")).trim();
        WHATSAPP_FROM = System.getenv().getOrDefault("TWILIO_WHATSAPP_FROM",
                props.getProperty("twilio.whatsapp.from", "whatsapp:+14155238886")).trim();
    }

    public static class ResultadoEnvio {
        public final boolean enviado;
        public final String detalle;

        public ResultadoEnvio(boolean enviado, String detalle) {
            this.enviado = enviado;
            this.detalle = detalle;
        }
    }

    public static String normalizarTelefono(String tel) {
        if (tel == null) {
            return "";
        }
        String limpio = tel.replaceAll("[^0-9]", "");
        if (limpio.length() == 10 && limpio.startsWith("3")) {
            return "57" + limpio;
        }
        return limpio;
    }

    public static boolean estaConfigurado() {
        return !ACCOUNT_SID.isEmpty() && !ACCOUNT_SID.startsWith("ACxxxx")
                && !AUTH_TOKEN.isEmpty() && !AUTH_TOKEN.equals("tu_auth_token_de_twilio");
    }

    public static ResultadoEnvio enviarMensajeWhatsApp(String celularDestino, String mensaje) {
        String telefono = normalizarTelefono(celularDestino);
        if (telefono.isEmpty()) {
            return new ResultadoEnvio(false, "Número de celular destino vacío o inválido.");
        }

        if (!estaConfigurado()) {
            return new ResultadoEnvio(false,
                    "Credenciales de Twilio pendientes en db.properties (twilio.account.sid / twilio.auth.token).");
        }

        try {
            String endpoint = "https://api.twilio.com/2010-04-01/Accounts/" + ACCOUNT_SID + "/Messages.json";
            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            String auth = ACCOUNT_SID + ":" + AUTH_TOKEN;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
            conn.setRequestProperty("Authorization", "Basic " + encodedAuth);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

            String otp = "000000";
            Matcher m = Pattern.compile("\\b(\\d{6})\\b").matcher(mensaje);
            if (m.find()) {
                otp = m.group(1);
            }

            String to = "whatsapp:+" + telefono;
            String contentVariables = "{\"1\":\"" + otp + "\",\"2\":\"10 min\"}";

            String payload = "From=" + URLEncoder.encode(WHATSAPP_FROM, StandardCharsets.UTF_8)
                    + "&To=" + URLEncoder.encode(to, StandardCharsets.UTF_8)
                    + "&ContentSid=" + URLEncoder.encode(CONTENT_SID, StandardCharsets.UTF_8)
                    + "&ContentVariables=" + URLEncoder.encode(contentVariables, StandardCharsets.UTF_8);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            if (status >= 200 && status < 300) {
                return new ResultadoEnvio(true, "Mensaje enviado por Twilio WhatsApp a +" + telefono);
            } else {
                String errorBody = "";
                try (InputStream err = conn.getErrorStream()) {
                    if (err != null) {
                        errorBody = new String(err.readAllBytes(), StandardCharsets.UTF_8);
                    }
                }
                System.err.println("[Twilio Error HTTP " + status + "] " + errorBody);
                return new ResultadoEnvio(false, "HTTP " + status + ": " + errorBody);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultadoEnvio(false, "Error de red conectando con Twilio: " + e.getMessage());
        }
    }
}

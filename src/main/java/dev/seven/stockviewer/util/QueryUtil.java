package dev.seven.stockviewer.util;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;

public class QueryUtil {
    private static final OkHttpClient client = new OkHttpClient();

    public static String getDettagliStock(String azione, String range) throws IOException {
        String s = URLEncoder.encode(azione, StandardCharsets.UTF_8);
        String url = "https://query2.finance.yahoo.com/v8/finance/chart/" + s + "?range=" + range + "&interval=1d";
        return cerca(url);
    }

    public static String getListaAzioni(String nome) throws IOException {
        String q = URLEncoder.encode(nome, StandardCharsets.UTF_8);
        String url = "https://query2.finance.yahoo.com/v1/finance/search?q=" + q;
        return cerca(url);
    }

    private static String cerca(String url) throws IOException {
        Request richiesta = new Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .build();
        try (Response response = client.newCall(richiesta).execute()) {
            if (response.body() == null) throw new IOException("Body della risposta vuoto.");
            return response.body().string();
        }
    }

    public static Azione parseJsonToAzione(String json) {
        JSONObject root = new JSONObject(json);
        if (root.getJSONObject("chart").get("error") != JSONObject.NULL) {
            throw new RuntimeException("Errore nel recupero dati da Yahoo Finance: " +
                    root.getJSONObject("chart").get("error"));
        }

        JSONObject result = root.getJSONObject("chart").getJSONArray("result").getJSONObject(0);
        JSONObject meta = result.getJSONObject("meta");

        String nome = meta.optString("longName", meta.optString("shortName", ""));
        String simbolo = meta.optString("symbol", "");
        String valuta = meta.optString("currency", "");
        String borsa = meta.optString("exchangeName", "");
        double valore = meta.optDouble("regularMarketPrice", Double.NaN);

        JSONArray timestampArray = result.optJSONArray("timestamp");
        if (timestampArray == null) {
            throw new RuntimeException("Timestamp non disponibile per " + simbolo);
        }

        JSONObject indicators = result.getJSONObject("indicators");
        JSONObject quote = indicators.getJSONArray("quote").getJSONObject(0);
        JSONArray openArray = quote.optJSONArray("open");
        JSONArray highArray = quote.optJSONArray("high");
        JSONArray lowArray = quote.optJSONArray("low");
        JSONArray closeArray = quote.optJSONArray("close");

        JSONArray adjCloseArray = null;
        if (indicators.has("adjclose")) {
            adjCloseArray = indicators.getJSONArray("adjclose")
                    .getJSONObject(0)
                    .optJSONArray("adjclose");
        }

        ArrayList<Date> date = new ArrayList<>();
        ArrayList<Double> apertura = new ArrayList<>();
        ArrayList<Double> massimo = new ArrayList<>();
        ArrayList<Double> minimo = new ArrayList<>();
        ArrayList<Double> chiusura = new ArrayList<>();
        ArrayList<Double> adjClose = new ArrayList<>();

        for (int i = 0; i < timestampArray.length(); i++) {
            long epochSeconds = timestampArray.getLong(i);
            Date d = new Date(epochSeconds * 1000L);

            if (openArray != null && i < openArray.length() && !openArray.isNull(i) &&
                    highArray != null && i < highArray.length() && !highArray.isNull(i) &&
                    lowArray != null && i < lowArray.length() && !lowArray.isNull(i) &&
                    closeArray != null && i < closeArray.length() && !closeArray.isNull(i)) {

                double open = openArray.getDouble(i);
                double high = highArray.getDouble(i);
                double low = lowArray.getDouble(i);
                double close = closeArray.getDouble(i);
                double adj = (adjCloseArray != null && i < adjCloseArray.length() && !adjCloseArray.isNull(i))
                        ? adjCloseArray.getDouble(i)
                        : close;

                date.add(d);
                apertura.add(open);
                massimo.add(high);
                minimo.add(low);
                chiusura.add(close);
                adjClose.add(adj);
            }
        }

        return new Azione(date, apertura, massimo, minimo, chiusura, adjClose,
                nome, simbolo, valuta, borsa, valore);
    }
}

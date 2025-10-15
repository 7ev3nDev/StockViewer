package dev.seven.stockviewer.gui;

import dev.seven.stockviewer.util.QueryUtil;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class Ricerca extends JFrame implements MouseListener {
    private final JTextField cerca = new JTextField(20);
    private final DefaultListModel<String> lista = new DefaultListModel<>();
    private final JList<String> risultati = new JList<>(lista);
    public Ricerca() {
        super("Ricerca azioni");

        setLayout(new BorderLayout(10, 10));

        JPanel pannello = new JPanel();
        pannello.add(new JLabel("Cerca titolo:"));
        pannello.add(cerca);
        JButton searchButton = new JButton("Cerca");
        pannello.add(searchButton);
        add(pannello, BorderLayout.NORTH);

        add(new JScrollPane(risultati), BorderLayout.CENTER);

        searchButton.addActionListener(e -> cerca());
        risultati.addMouseListener(this);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void cerca() {
        String query = cerca.getText();
        lista.clear();
        if (query == null || query.isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Inserisci una query di ricerca.",
                    "Attenzione",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String json = QueryUtil.getListaAzioni(query);
            JSONObject obj = new JSONObject(json);
            JSONArray quotes = obj.optJSONArray("quotes");
            if (quotes == null) {
                JOptionPane.showMessageDialog(this,
                        "Nessun risultato.",
                        "Attenzione",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            for (int i = 0; i < quotes.length(); i++) {
                JSONObject q = quotes.getJSONObject(i);
                String name = q.optString("shortname", q.optString("longname", "Sconosciuto"));
                String symbol = q.optString("symbol", "");
                lista.addElement(name + " (" + symbol + ")");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Errore nel caricamento dati:\n" + ex.getMessage(),
                    "Errore",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
            String selezione = risultati.getSelectedValue();
            if (selezione != null && selezione.contains("(")) {
                String risultato = selezione.substring(selezione.indexOf('(') + 1, selezione.indexOf(')'));
                new Visualizza(risultato);
            }
        }
    }

    @Override
    public void mousePressed(MouseEvent mouseEvent) {
    }

    @Override
    public void mouseReleased(MouseEvent mouseEvent) {
    }

    @Override
    public void mouseEntered(MouseEvent mouseEvent) {
    }

    @Override
    public void mouseExited(MouseEvent mouseEvent) {
    }
}
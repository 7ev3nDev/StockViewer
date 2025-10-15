package dev.seven.stockviewer.gui;

import dev.seven.stockviewer.util.Azione;
import dev.seven.stockviewer.util.QueryUtil;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Date;

public class Visualizza extends JFrame implements ActionListener {
    private Azione azione;
    private final String symbol;
    private JComboBox<String> rangeSelector;
    private ChartPanel chartPanel;
    private JLabel prezzoLabel;
    private JFreeChart chart;
    private JButton btnAggiorna, btnEsporta;

    public Visualizza(String symbol) {
        this.symbol = symbol;
        initUI("5d");
    }

    private void initUI(String range) {
        getContentPane().removeAll();
        setLayout(new BorderLayout(10, 10));

        try {
            String json = QueryUtil.getDettagliStock(symbol, range);
            azione = QueryUtil.parseJsonToAzione(json);

            setTitle("Dettaglio azione - " + azione.getNome());

            //Header
            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 5, 25));
            topPanel.setBackground(UIManager.getColor("Panel.background"));

            //Titolo
            JLabel titolo = new JLabel(azione.getNome() + " (" + azione.getSimbolo() + ")");
            titolo.setFont(titolo.getFont().deriveFont(Font.BOLD, 18f));

            //Borsa e valuta
            JLabel sottoTitolo = new JLabel(
                    String.format("Borsa: %s   •   Valuta: %s", azione.getBorsa(), azione.getValuta())
            );
            sottoTitolo.setFont(sottoTitolo.getFont().deriveFont(Font.PLAIN, 12f));
            sottoTitolo.setForeground(new Color(180, 180, 180));

            //Prezzo
            prezzoLabel = new JLabel(String.format("€%.2f", azione.getValore()));
            prezzoLabel.setFont(prezzoLabel.getFont().deriveFont(Font.BOLD, 24f));
            prezzoLabel.setForeground(new Color(0, 220, 120));

            //Contenitore sinistro
            JPanel headerLeft = new JPanel();
            headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
            headerLeft.setOpaque(false);
            headerLeft.add(titolo);
            headerLeft.add(sottoTitolo);
            headerLeft.add(Box.createVerticalStrut(6));
            headerLeft.add(prezzoLabel);

            // Menu a tendina, bottone aggiorna e esporta XML
            String[] intervalli = {"5d", "1mo", "3mo", "6mo", "1y", "2y", "5y", "10y", "ytd", "max"};
            rangeSelector = new JComboBox<>(intervalli);
            rangeSelector.setSelectedItem(range);

            btnAggiorna = new JButton("Aggiorna");
            btnAggiorna.addActionListener(this);

            btnEsporta= new JButton("Esporta XML");
            btnEsporta.addActionListener(this);

            JPanel rightPanel = new JPanel();
            rightPanel.setOpaque(false);
            rightPanel.setLayout(new BorderLayout());
            JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            topRight.setOpaque(false);
            topRight.add(new JLabel("Intervallo:"));
            topRight.add(rangeSelector);
            topRight.add(btnAggiorna);
            JPanel bottomRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottomRight.setOpaque(false);
            bottomRight.add(btnEsporta);
            rightPanel.add(topRight, BorderLayout.NORTH);
            rightPanel.add(bottomRight, BorderLayout.CENTER);
            topPanel.add(headerLeft, BorderLayout.WEST);
            topPanel.add(rightPanel, BorderLayout.EAST);
            add(topPanel, BorderLayout.NORTH);

            //Grafico
            TimeSeries series = new TimeSeries("Chiusura");
            ArrayList<Double> chiusure = azione.getChiusura();
            ArrayList<Date> date = azione.getDate();

            for (int i = 0; i < date.size(); i++) {
                Date d = date.get(i);
                Double value = chiusure.get(i);
                if (value != null && value >= 0) {
                    series.add(new Day(d), value);
                }
            }

            TimeSeriesCollection dataset = new TimeSeriesCollection();
            dataset.addSeries(series);

            chart = ChartFactory.createTimeSeriesChart(
                    "",
                    "",
                    "Prezzo (€)",
                    dataset,
                    false,
                    true,
                    false
            );

            XYPlot plot = chart.getXYPlot();
            chart.setBackgroundPaint(Color.DARK_GRAY);
            plot.setBackgroundPaint(Color.DARK_GRAY);
            plot.setDomainGridlinePaint(Color.GRAY);
            plot.setRangeGridlinePaint(Color.GRAY);
            plot.getDomainAxis().setLabelPaint(Color.WHITE);
            plot.getDomainAxis().setTickLabelPaint(Color.WHITE);
            plot.getRangeAxis().setLabelPaint(Color.WHITE);
            plot.getRangeAxis().setTickLabelPaint(Color.WHITE);
            plot.getRenderer().setSeriesPaint(0, new Color(0, 220, 120));
            plot.getRenderer().setSeriesStroke(0, new BasicStroke(2.0f));

            chartPanel = new ChartPanel(chart);
            chartPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
            add(chartPanel, BorderLayout.CENTER);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Errore nel caricamento dati:\n" + e.getMessage(),
                    "Errore",
                    JOptionPane.ERROR_MESSAGE);
        }

        revalidate();
        repaint();

        setSize(700, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == btnAggiorna) {
            String nuovoRange = (String) rangeSelector.getSelectedItem();
            initUI(nuovoRange);
        } else if (source == btnEsporta) {
            try {
                JAXBContext context = JAXBContext.newInstance(Azione.class);
                Marshaller marshaller = context.createMarshaller();
                marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new java.io.File(azione.getSimbolo() + ".xml"));
                int option = fileChooser.showSaveDialog(this);

                if (option == JFileChooser.APPROVE_OPTION) {
                    java.io.File file = fileChooser.getSelectedFile();
                    marshaller.marshal(azione, file);
                    JOptionPane.showMessageDialog(this,
                            "Esportazione completata: " + file.getAbsolutePath(),
                            "Successo",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Errore durante l'esportazione XML:\n" + ex.getMessage(),
                        "Errore",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}


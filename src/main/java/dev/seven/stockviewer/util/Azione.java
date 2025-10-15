package dev.seven.stockviewer.util;

import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.Date;

@XmlRootElement
public class Azione {
    private ArrayList<Date> date;
    private ArrayList<Double> apertura;
    private ArrayList<Double> massimo;
    private ArrayList<Double> minimo;
    private ArrayList<Double> chiusura;
    private ArrayList<Double> adjClose;

    private String nome;
    private String simbolo;
    private String valuta;
    private String borsa;
    private double valore;

    //Necessario per JAXB
    public Azione() {}

    public Azione(ArrayList<Date> date,
                  ArrayList<Double> apertura,
                  ArrayList<Double> massimo,
                  ArrayList<Double> minimo,
                  ArrayList<Double> chiusura,
                  ArrayList<Double> adjClose,
                  String nome, String simbolo, String valuta,  String borsa, double valore) {
        this.date = date;
        this.apertura = apertura;
        this.massimo = massimo;
        this.minimo = minimo;
        this.chiusura = chiusura;
        this.adjClose = adjClose;

        this.nome = nome;
        this.simbolo = simbolo;
        this.valuta = valuta;
        this.borsa = borsa;
        this.valore =  valore;
    }

    public ArrayList<Date> getDate() {
        return date;
    }

    public ArrayList<Double> getApertura() {
        return apertura;
    }

    public ArrayList<Double> getMassimo() {
        return massimo;
    }

    public ArrayList<Double> getMinimo() {
        return minimo;
    }

    public ArrayList<Double> getChiusura() {
        return chiusura;
    }

    public ArrayList<Double> getAdjClose() {
        return adjClose;
    }

    public String getNome() {
        return nome;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public String getValuta() {
        return valuta;
    }

    public String getBorsa() {
        return borsa;
    }

    public double getValore() {
        return valore;
    }

    public void setDate(ArrayList<Date> date) {
        this.date = date;
    }

    public void setApertura(ArrayList<Double> apertura) {
        this.apertura = apertura;
    }

    public void setMassimo(ArrayList<Double> massimo) {
        this.massimo = massimo;
    }

    public void setMinimo(ArrayList<Double> minimo) {
        this.minimo = minimo;
    }

    public void setChiusura(ArrayList<Double> chiusura) {
        this.chiusura = chiusura;
    }

    public void setAdjClose(ArrayList<Double> adjClose) {
        this.adjClose = adjClose;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setSimbolo(String simbolo) {
        this.simbolo = simbolo;
    }

    public void setValuta(String valuta) {
        this.valuta = valuta;
    }

    public void setBorsa(String borsa) {
        this.borsa = borsa;
    }

    public void setValore(double valore) {
        this.valore = valore;
    }
}

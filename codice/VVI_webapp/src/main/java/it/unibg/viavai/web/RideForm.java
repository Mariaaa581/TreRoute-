package it.unibg.viavai.web;

import java.util.ArrayList;
import java.util.List;

/**
 * Quello che il conducente scrive nella pagina «Pubblica un passaggio». I valori restano testo, così se
 * qualcosa non va la pagina li mostra di nuovo come erano (GUI.6). Li controlla RideController.
 */
public class RideForm {

    private String vehicle = "";
    private String from = "";
    private String to = "";
    private String time = "";
    private List<String> days = new ArrayList<>();
    private String seats = "";
    private String price = "";
    private String meetingPoint = "";
    private String notes = "";
    private String tolls = "";
    private String luggage = "";

    /** @return la posizione del veicolo scelto nell'elenco del conducente */
    public String getVehicle() {
        return vehicle;
    }

    /** @param vehicle la posizione del veicolo scelto */
    public void setVehicle(String vehicle) {
        this.vehicle = vehicle;
    }

    /** @return il nome della zona di partenza */
    public String getFrom() {
        return from;
    }

    /** @param from il nome della zona di partenza */
    public void setFrom(String from) {
        this.from = from;
    }

    /** @return il nome della zona di arrivo */
    public String getTo() {
        return to;
    }

    /** @param to il nome della zona di arrivo */
    public void setTo(String to) {
        this.to = to;
    }

    /** @return l'orario di partenza, per esempio 07:30 */
    public String getTime() {
        return time;
    }

    /** @param time l'orario di partenza */
    public void setTime(String time) {
        this.time = time;
    }

    /** @return i giorni scelti, per esempio MONDAY */
    public List<String> getDays() {
        return days;
    }

    /** @param days i giorni scelti */
    public void setDays(List<String> days) {
        this.days = days;
    }

    /** @return i posti offerti */
    public String getSeats() {
        return seats;
    }

    /** @param seats i posti offerti */
    public void setSeats(String seats) {
        this.seats = seats;
    }

    /** @return il prezzo per persona a viaggio, in euro */
    public String getPrice() {
        return price;
    }

    /** @param price il prezzo per persona a viaggio */
    public void setPrice(String price) {
        this.price = price;
    }

    /** @return il punto d'incontro, facoltativo */
    public String getMeetingPoint() {
        return meetingPoint;
    }

    /** @param meetingPoint il punto d'incontro */
    public void setMeetingPoint(String meetingPoint) {
        this.meetingPoint = meetingPoint;
    }

    /** @return le note, facoltative */
    public String getNotes() {
        return notes;
    }

    /** @param notes le note */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /** @return i pedaggi, facoltativi */
    public String getTolls() {
        return tolls;
    }

    /** @param tolls i pedaggi */
    public void setTolls(String tolls) {
        this.tolls = tolls;
    }

    /** @return i bagagli, facoltativi */
    public String getLuggage() {
        return luggage;
    }

    /** @param luggage i bagagli */
    public void setLuggage(String luggage) {
        this.luggage = luggage;
    }
}
package com.example.concursorobotica.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Coach {

    private int id;
    private StringProperty nombre = new SimpleStringProperty();
    private StringProperty correo = new SimpleStringProperty();
    private StringProperty categoria = new SimpleStringProperty();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre.get(); }
    public void setNombre(String val) { nombre.set(val); }
    public StringProperty nombreProperty() { return nombre; }

    public String getCorreo() { return correo.get(); }
    public void setCorreo(String val) { correo.set(val); }
    public StringProperty correoProperty() { return correo; }

    public String getCategoria() { return categoria.get(); }
    public void setCategoria(String val) { categoria.set(val); }
    public StringProperty categoriaProperty() { return categoria; }
}

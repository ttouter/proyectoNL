package com.example.concursorobotica.util;

import com.example.concursorobotica.DatabaseConnection;
import com.example.concursorobotica.model.Coach;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CoachDAO {

    // Obtener coaches que NO pertenecen a la categoría enviada
    public List<Coach> obtenerCoachesExcluyendoCategoria(String categoriaProhibida) {
        List<Coach> lista = new ArrayList<>();

        String sql = "SELECT * FROM coaches WHERE categoria <> ? AND es_juez = 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, categoriaProhibida);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Coach c = new Coach();
                c.setId(rs.getInt("id"));
                c.setNombre(rs.getString("nombre"));
                c.setCorreo(rs.getString("correo"));
                c.setCategoria(rs.getString("categoria"));
                lista.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Convertir coach en juez
    public boolean convertirEnJuez(int coachId) {
        String sql = "UPDATE coaches SET es_juez = 1 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, coachId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

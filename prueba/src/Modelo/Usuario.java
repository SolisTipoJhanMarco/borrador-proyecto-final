/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author USER
 */
public class Usuario {
      private String nombreUsuario;
    private String contrasena;
    private int nivelAcceso;

    public Usuario(String nombreUsuario, String contrasena, int nivelAcceso) {
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.nivelAcceso = nivelAcceso;
    }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getContrasena() { return contrasena; }
    public int getNivelAcceso() { return nivelAcceso; }
}

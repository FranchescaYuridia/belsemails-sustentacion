package com.belsemerch.mailing.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utilidad para generar el hash BCrypt de una contrasena (por ejemplo, para crear un usuario a mano).
 * La contrasena se recibe como argumento para no dejarla escrita en el codigo:
 *
 *     PasswordHashGenerator "MiContrasenaSegura"
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.err.println("Uso: PasswordHashGenerator <contrasena>");
            return;
        }

        System.out.println(new BCryptPasswordEncoder().encode(args[0]));
    }
}

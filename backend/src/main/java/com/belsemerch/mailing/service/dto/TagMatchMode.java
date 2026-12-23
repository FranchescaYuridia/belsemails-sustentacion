package com.belsemerch.mailing.service.dto;

/**
 * Como combinar varias etiquetas al elegir destinatarios.
 * ANY: la empresa tiene al menos una de las etiquetas (suma de grupos).
 * ALL: la empresa tiene todas las etiquetas (interseccion, grupo mas especifico).
 */
public enum TagMatchMode {
    ANY,
    ALL
}

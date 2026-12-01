package com.eventos.dao;

/** Resultado de la inscripción atómica; el Service lo traduce a excepciones de negocio. */
public enum ResultadoRegistro { OK, SESION_NO_EXISTE, SIN_CUPO, DUPLICADO }

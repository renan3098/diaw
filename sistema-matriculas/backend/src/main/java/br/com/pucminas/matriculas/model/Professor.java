package br.com.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("professores")
public class Professor extends Usuario {

    @Override
    public Perfil getPerfil() { return Perfil.PROFESSOR; }
}

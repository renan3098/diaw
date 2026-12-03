package br.com.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("secretarias")
public class Secretaria extends Usuario {

    @Override
    public Perfil getPerfil() { return Perfil.SECRETARIA; }
}

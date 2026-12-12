package com.fenix.configuration;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class RecursoModelAssembler implements RepresentationModelAssembler<RecursoModelAssembler.Recurso, EntityModel<Object>> {

    public record Recurso(Object contenido,String ruta) {}

    @Override
    public EntityModel<Object> toModel(Recurso recurso) {
        return EntityModel.of(recurso.contenido(),Link.of(recurso.ruta()).withSelfRel());
    }

    public <T> ResponseEntity<T> respuesta(T dto,String ruta) {
        var model = toModel(new Recurso(dto,ruta));
        String enlace = model.getRequiredLink("self").toString();
        return ResponseEntity.ok().header("Link",enlace).body(dto);
    }
}

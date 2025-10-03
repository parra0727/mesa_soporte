/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.FAQ
 *  com.mantenimiento.mesa_soporte.repositories.FAQRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.mantenimiento.mesa_soporte.repositories;

import com.mantenimiento.mesa_soporte.models.FAQ;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FAQRepository
extends JpaRepository<FAQ, Long> {
    public List<FAQ> findByCategoria(String var1);

    public List<FAQ> findByPreguntaContainingIgnoreCase(String var1);

    public List<FAQ> findByPalabrasClaveContainingIgnoreCase(String var1);

    public List<FAQ> findTop10ByOrderByVecesVistaDesc();
}


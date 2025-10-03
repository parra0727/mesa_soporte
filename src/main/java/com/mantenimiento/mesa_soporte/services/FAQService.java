/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.FAQ
 *  com.mantenimiento.mesa_soporte.repositories.FAQRepository
 *  com.mantenimiento.mesa_soporte.services.FAQService
 *  com.mantenimiento.mesa_soporte.services.GroqService
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.mantenimiento.mesa_soporte.services;

import com.mantenimiento.mesa_soporte.models.FAQ;
import com.mantenimiento.mesa_soporte.repositories.FAQRepository;
import com.mantenimiento.mesa_soporte.services.GroqService;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FAQService {
    @Autowired
    private FAQRepository faqRepository;
    @Autowired
    private GroqService groqService;

    public List<FAQ> buscarConIA(String preguntaUsuario) {
        System.out.println("\ud83d\udd0d Buscando FAQs con IA para: " + preguntaUsuario);
        List todasLasFAQs = this.faqRepository.findAll();
        if (todasLasFAQs.isEmpty()) {
            return List.of();
        }
        return this.faqRepository.findByPreguntaContainingIgnoreCase(preguntaUsuario);
    }

    public FAQ crearFAQ(String pregunta, String respuesta, String categoria, String palabrasClave) {
        FAQ faq = new FAQ(pregunta, respuesta, categoria, palabrasClave);
        return (FAQ)this.faqRepository.save((Object)faq);
    }

    public List<FAQ> obtenerTodas() {
        return this.faqRepository.findAll();
    }

    public List<FAQ> obtenerPorCategoria(String categoria) {
        return this.faqRepository.findByCategoria(categoria);
    }

    public Optional<FAQ> obtenerPorId(Long id) {
        Optional faq = this.faqRepository.findById((Object)id);
        if (faq.isPresent()) {
            FAQ f = (FAQ)faq.get();
            f.incrementarVistas();
            this.faqRepository.save((Object)f);
        }
        return faq;
    }

    public List<FAQ> obtenerMasPopulares() {
        return this.faqRepository.findTop10ByOrderByVecesVistaDesc();
    }

    public void inicializarFAQsEjemplo() {
        if (this.faqRepository.count() == 0L) {
            System.out.println("\ud83d\udcda Creando FAQs de ejemplo...");
            this.crearFAQ("\u00bfC\u00f3mo recupero mi contrase\u00f1a de Windows?", "1. Reinicia el equipo\n2. En la pantalla de inicio presiona Shift + Reiniciar\n3. Selecciona 'Solucionar problemas'\n4. Ve a 'Opciones avanzadas' > 'S\u00edmbolo del sistema'\n5. Escribe: net user [tu_usuario] [nueva_contrase\u00f1a]", "Contrase\u00f1as", "contrase\u00f1a,password,olvid\u00e9,recuperar,windows");
            this.crearFAQ("Mi internet va muy lento, \u00bfqu\u00e9 hago?", "1. Reinicia tu router (descon\u00e9ctalo 30 segundos)\n2. Verifica que no haya muchos dispositivos conectados\n3. Ac\u00e9rcate al router si usas WiFi\n4. Ejecuta un test de velocidad en speedtest.net\n5. Si el problema persiste, contacta a tu proveedor", "Internet", "internet,lento,wifi,velocidad,conexi\u00f3n");
            this.crearFAQ("\u00bfC\u00f3mo actualizo Windows?", "1. Ve a Configuraci\u00f3n (Windows + I)\n2. Click en 'Actualizaci\u00f3n y seguridad'\n3. Click en 'Windows Update'\n4. Presiona 'Buscar actualizaciones'\n5. Instala las actualizaciones disponibles\n6. Reinicia el equipo", "Sistema", "actualizar,windows,update,versi\u00f3n");
            this.crearFAQ("Mi computadora est\u00e1 muy lenta", "Causas comunes:\n1. Disco lleno (libera espacio)\n2. Muchos programas al inicio (revisa el administrador de tareas)\n3. Virus/malware (escanea con antivirus)\n4. Disco duro antiguo (considera actualizar a SSD)\n5. Poca RAM (m\u00ednimo 8GB recomendado)", "Rendimiento", "lenta,lento,rendimiento,tarda,demora");
            this.crearFAQ("\u00bfC\u00f3mo hago backup de mis archivos?", "Opciones:\n1. USB/Disco externo: Copia manual de carpetas importantes\n2. OneDrive: Autom\u00e1tico en Windows (15GB gratis)\n3. Google Drive: 15GB gratis\n4. Backup de Windows: Configuraci\u00f3n > Actualizaci\u00f3n y seguridad > Copia de seguridad", "Archivos", "backup,respaldo,copiar,guardar,archivos");
            System.out.println("\u2705 FAQs de ejemplo creadas");
        }
    }

    public String buscarOGenerarRespuesta(String preguntaUsuario) {
        System.out.println("\ud83d\udd0d Buscando respuesta para: " + preguntaUsuario);
        List resultados = this.faqRepository.findByPreguntaContainingIgnoreCase(preguntaUsuario);
        if (!resultados.isEmpty()) {
            FAQ faqEncontrada = (FAQ)resultados.get(0);
            faqEncontrada.incrementarVistas();
            this.faqRepository.save((Object)faqEncontrada);
            return faqEncontrada.getRespuesta();
        }
        System.out.println("\u26a0\ufe0f FAQ no encontrada, generando respuesta con IA...");
        String prompt = String.format("Un usuario pregunta: '%s'\n\nProporciona una respuesta clara y \u00fatil de soporte t\u00e9cnico (m\u00e1ximo 200 palabras). Si es un problema com\u00fan, da pasos espec\u00edficos para resolverlo.", preguntaUsuario);
        return this.groqService.enviarMensaje(prompt);
    }
}


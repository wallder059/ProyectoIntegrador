package com.example.proyectointegrador1.utils;

import com.example.proyectointegrador1.api.models.dto.BookingDetailDto;
import com.example.proyectointegrador1.api.models.dto.MachineDetailDto;
import com.example.proyectointegrador1.models.Booking;
import com.example.proyectointegrador1.models.Machine;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.models.enums.BookingStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidades para convertir entre modelos antiguos y nuevos
 * Facilita la migración gradual
 */
public class ModelConverter {

    /**
     * Convierte MachineDetailDto a Maquinaria (modelo antiguo)
     */
    @Deprecated
    public static Maquinaria toMaquinaria(MachineDetailDto dto) {
        if (dto == null) return null;
        
        Maquinaria maq = new Maquinaria();
        maq.setId(dto.getId());
        maq.setNombre(dto.getTitle());
        maq.setDescripcion(dto.getDescription());
        
        // Convertir categoría - el enum MachineCategory tiene valores: Servicios, Semillas, Caña
        android.util.Log.d("ModelConverter", "=== CONVERSIÓN DE CATEGORÍA ===");
        android.util.Log.d("ModelConverter", "Máquina: " + dto.getTitle());
        
        com.example.proyectointegrador1.models.enums.MachineCategory category = dto.getCategory();
        android.util.Log.d("ModelConverter", "Category desde DTO: " + category + " (type: " + (category != null ? category.getClass().getName() : "null") + ")");
        
        if (category != null) {
            String categoriaStr = category.name(); // Esto retorna "Caña", "Semillas", "Servicios"
            android.util.Log.d("ModelConverter", "Nombre del enum: '" + categoriaStr + "'");
            android.util.Log.d("ModelConverter", "toString(): '" + category.toString() + "'");
            
            // Usar switch directo sobre el enum para mayor precisión
            switch (category) {
                case Caña:
                    maq.setCategoria(Maquinaria.CATEGORIA_CANA);
                    android.util.Log.d("ModelConverter", "✓✓✓ Máquina '" + dto.getTitle() + "' asignada a CAÑA");
                    break;
                case Semillas:
                    maq.setCategoria(Maquinaria.CATEGORIA_SEMILLAS);
                    android.util.Log.d("ModelConverter", "✓✓✓ Máquina '" + dto.getTitle() + "' asignada a SEMILLAS");
                    break;
                case Servicios:
                    maq.setCategoria(Maquinaria.CATEGORIA_SERVICIO);
                    android.util.Log.d("ModelConverter", "✓✓✓ Máquina '" + dto.getTitle() + "' asignada a SERVICIO");
                    break;
                default:
                    // Por defecto, asignar una categoría si no coincide
                    android.util.Log.w("ModelConverter", "⚠⚠⚠ Categoría desconocida en switch: '" + categoriaStr + "' para máquina '" + dto.getTitle() + "', asignando SERVICIO por defecto");
                    android.util.Log.w("ModelConverter", "  Valores posibles del enum: Caña, Semillas, Servicios");
                    maq.setCategoria(Maquinaria.CATEGORIA_SERVICIO);
                    break;
            }
        } else {
            // Si no hay categoría, asignar una por defecto
            android.util.Log.w("ModelConverter", "⚠⚠⚠ Categoría es NULL para máquina '" + dto.getTitle() + "'");
            android.util.Log.w("ModelConverter", "  Esto puede indicar que el enum no se deserializó correctamente desde el JSON");
            android.util.Log.w("ModelConverter", "  Asignando SERVICIO por defecto (DEBERÍA REVISAR LOS LOGS DEL TypeAdapter)");
            maq.setCategoria(Maquinaria.CATEGORIA_SERVICIO);
        }
        
        // Debug final: verificar categoría asignada
        android.util.Log.d("ModelConverter", "RESULTADO FINAL - Máquina '" + maq.getNombre() + "' → Categoría: " + maq.getCategoria());
        android.util.Log.d("ModelConverter", "=====================================");
        
        // Debug: verificar categoría asignada
        android.util.Log.d("ModelConverter", "Máquina '" + maq.getNombre() + "' asignada a categoría: " + maq.getCategoria());
        
        // Precio de tarifa base
        if (dto.getCategoryData() != null && dto.getCategoryData().getTarifaBase() != null) {
            maq.setPrecioPorDia(dto.getCategoryData().getTarifaBase().doubleValue());
        }
        
        maq.setPrestadorId(dto.getProviderId());
        
        // Pasar las fotos (URLs) desde el DTO al modelo Maquinaria
        if (dto.getPhotos() != null && !dto.getPhotos().isEmpty()) {
            maq.setImagenes(dto.getPhotos());
            android.util.Log.d("ModelConverter", "Fotos asignadas a máquina '" + dto.getTitle() + "': " + dto.getPhotos().size() + " foto(s)");
            for (int i = 0; i < dto.getPhotos().size(); i++) {
                android.util.Log.d("ModelConverter", "  Foto " + (i + 1) + ": " + dto.getPhotos().get(i));
            }
        } else {
            maq.setImagenes(new ArrayList<>());
            android.util.Log.d("ModelConverter", "No hay fotos para la máquina '" + dto.getTitle() + "'");
        }
        
        maq.setFechaCreacion(dto.getCreatedAt());
        
        // Estado
        if (dto.getIsActive() != null && !dto.getIsActive()) {
            maq.setEstado(Maquinaria.ESTADO_OCUPADO);
        } else {
            maq.setEstado(Maquinaria.ESTADO_DISPONIBLE);
        }
        
        return maq;
    }

    /**
     * Convierte BookingDetailDto a Reserva (modelo antiguo)
     */
    @Deprecated
    public static Reserva toReserva(BookingDetailDto dto) {
        if (dto == null) return null;
        
        Reserva reserva = new Reserva();
        reserva.setId(dto.getId());
        reserva.setClienteId(dto.getRenterId());
        reserva.setMaquinariaId(dto.getMachineId());
        reserva.setFechaInicio(dto.getStart());
        reserva.setFechaFin(dto.getEnd());
        
        // Calcular días
        if (dto.getStart() != null && dto.getEnd() != null) {
            long diff = dto.getEnd().getTime() - dto.getStart().getTime();
            int dias = (int) (diff / (1000 * 60 * 60 * 24)) + 1;
            reserva.setDias(dias);
        }
        
        // Precio total
        if (dto.getTotalPrice() != null) {
            reserva.setPrecioTotal(dto.getTotalPrice().doubleValue());
        }
        
        // Estado
        if (dto.getStatus() != null) {
            BookingStatus status = BookingStatus.fromString(dto.getStatus());
            if (status != null) {
                switch (status) {
                    case Pending:
                        reserva.setEstado(Reserva.ESTADO_PENDIENTE);
                        break;
                    case Confirmed:
                        reserva.setEstado(Reserva.ESTADO_CONFIRMADA);
                        break;
                    case Canceled:
                        reserva.setEstado(Reserva.ESTADO_CANCELADA);
                        break;
                    case Finished:
                        reserva.setEstado(Reserva.ESTADO_COMPLETADA);
                        break;
                }
            }
        }
        
        reserva.setFechaCreacion(dto.getCreatedAt());
        return reserva;
    }

    /**
     * Convierte List<MachineDetailDto> a List<Maquinaria>
     */
    @Deprecated
    public static List<Maquinaria> toMaquinariaList(List<MachineDetailDto> dtos) {
        if (dtos == null) return new ArrayList<>();
        List<Maquinaria> result = new ArrayList<>();
        for (MachineDetailDto dto : dtos) {
            Maquinaria maq = toMaquinaria(dto);
            if (maq != null) {
                result.add(maq);
            }
        }
        return result;
    }

    /**
     * Convierte List<BookingDetailDto> a List<Reserva>
     */
    @Deprecated
    public static List<Reserva> toReservaList(List<BookingDetailDto> dtos) {
        if (dtos == null) return new ArrayList<>();
        List<Reserva> result = new ArrayList<>();
        for (BookingDetailDto dto : dtos) {
            Reserva reserva = toReserva(dto);
            if (reserva != null) {
                result.add(reserva);
            }
        }
        return result;
    }
}

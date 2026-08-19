package com.example.proyectoAso.business.impl;

import com.example.proyectoAso.business.dao.ProyectoDAO;
import com.example.proyectoAso.business.dto.ResponseDTO;
import com.example.proyectoAso.business.mapper.MapperGetAso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Habilita el soporte de Mockito en JUnit 5
class ProyectoGetAsoImplTest {

    @Mock // Crea una simulación (mock) de MapperGetAso
    private MapperGetAso mapperGetAso;

    @InjectMocks // Inyecta automáticamente los @Mock declarados dentro de una instancia real de ProyectoGetAsoImpl
    private ProyectoGetAsoImpl proyectoGetAsoImpl;

    private ResponseDTO responseDTOMock;

    @BeforeEach // Al momento de ejecutar los test, la primera accionq ue realiza es toda aquella que este dentro del before
    void setUp() {
        // Objeto de respuesta simulado que entregará el mapper
        responseDTOMock = new ResponseDTO();
        responseDTOMock.setMensaje("Buen dia Felipe, que tengas un buen dia");
        responseDTOMock.setEstado(true);
    }

    @Test
    void proyectoGetAsoImpl_Exitoso() {
        // 1. Configuracion - Configurar el comportamiento esperado del Mock
        when(mapperGetAso.toDTO(any(ProyectoDAO.class))).thenReturn(responseDTOMock);

        // 2. Ejecucion - Ejecutar el metodo a probar
        ResponseDTO resultado = proyectoGetAsoImpl.informacionUsuario();

        // 3. Validar - Verificar los resultados de forma individual
        assertNotNull(resultado, "El resultado no debe ser nulo");
        assertEquals("Buen dia Felipe, que tengas un buen dia", resultado.getMensaje());
        assertTrue(resultado.isEstado());

        // 4. Verificar - Verificar que el mapper fue invocado exactamente 1 vez
        verify(mapperGetAso, times(1)).toDTO(any(ProyectoDAO.class));
    }
}
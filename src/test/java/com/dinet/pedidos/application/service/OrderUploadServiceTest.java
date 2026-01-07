package com.dinet.pedidos.application.service;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.UploadResult;
import com.dinet.pedidos.domain.model.Zone;
import com.dinet.pedidos.domain.port.out.ClientRepository;
import com.dinet.pedidos.domain.port.out.IdempotencyRepository;
import com.dinet.pedidos.domain.port.out.OrderRepository;
import com.dinet.pedidos.domain.port.out.ZoneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderUploadServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ZoneRepository zoneRepository;

    @Mock
    private IdempotencyRepository idempotencyRepository;

    private OrderUploadService orderUploadService;

    @BeforeEach
    void setUp() {
        CsvParserService csvParserService = new CsvParserService();
        HashService hashService = new HashService();
        orderUploadService = new OrderUploadService(
                csvParserService,
                hashService,
                orderRepository,
                clientRepository,
                zoneRepository,
                idempotencyRepository,
                500,
                "America/Lima"
        );
    }

    @Test
    void shouldProcessValidOrders() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2026-08-10,PENDIENTE,ZONA1,true
                P002,CLI-456,2026-08-12,ENTREGADO,ZONA5,false
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(new HashSet<>());
        when(clientRepository.findAllByIds(any())).thenReturn(createClientsMap());
        when(zoneRepository.findAllByIds(any())).thenReturn(createZonesMap());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertEquals(2, result.getTotalProcessed());
        assertEquals(2, result.getSaved());
        assertEquals(0, result.getWithErrors());
        assertFalse(result.isAlreadyProcessed());
        verify(orderRepository).saveAll(any());
        verify(idempotencyRepository).save(any());
    }

    @Test
    void shouldRejectAlreadyProcessedFile() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2026-08-10,PENDIENTE,ZONA1,true
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(true);

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertTrue(result.isAlreadyProcessed());
        verify(orderRepository, never()).saveAll(any());
        verify(idempotencyRepository, never()).save(any());
    }

    @Test
    void shouldRejectDuplicateOrderNumbers() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2026-08-10,PENDIENTE,ZONA1,false
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(Set.of("P001"));
        when(clientRepository.findAllByIds(any())).thenReturn(createClientsMap());
        when(zoneRepository.findAllByIds(any())).thenReturn(createZonesMap());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertEquals(1, result.getTotalProcessed());
        assertEquals(0, result.getSaved());
        assertEquals(1, result.getWithErrors());
    }

    @Test
    void shouldRejectOrdersWithNonExistentClients() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-NONEXISTENT,2026-08-10,PENDIENTE,ZONA1,false
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(new HashSet<>());
        when(clientRepository.findAllByIds(any())).thenReturn(new HashMap<>());
        when(zoneRepository.findAllByIds(any())).thenReturn(createZonesMap());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertEquals(1, result.getTotalProcessed());
        assertEquals(0, result.getSaved());
        assertEquals(1, result.getWithErrors());
    }

    @Test
    void shouldRejectOrdersWithNonExistentZones() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2026-08-10,PENDIENTE,ZONA-INVALID,false
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(new HashSet<>());
        when(clientRepository.findAllByIds(any())).thenReturn(createClientsMap());
        when(zoneRepository.findAllByIds(any())).thenReturn(new HashMap<>());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertEquals(1, result.getTotalProcessed());
        assertEquals(0, result.getSaved());
        assertEquals(1, result.getWithErrors());
    }

    @Test
    void shouldRejectRefrigerationInNonSupportingZone() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2026-08-10,PENDIENTE,ZONA3,true
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(new HashSet<>());
        when(clientRepository.findAllByIds(any())).thenReturn(createClientsMap());
        when(zoneRepository.findAllByIds(any())).thenReturn(createZonesMap());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertEquals(1, result.getTotalProcessed());
        assertEquals(0, result.getSaved());
        assertEquals(1, result.getWithErrors());
    }

    @Test
    void shouldProcessMixedValidAndInvalidOrders() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2026-08-10,PENDIENTE,ZONA1,false
                P002,CLI-INVALID,2026-08-10,PENDIENTE,ZONA1,false
                P003,CLI-456,2026-08-12,ENTREGADO,ZONA5,false
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(new HashSet<>());
        when(clientRepository.findAllByIds(any())).thenReturn(createClientsMap());
        when(zoneRepository.findAllByIds(any())).thenReturn(createZonesMap());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertEquals(3, result.getTotalProcessed());
        assertEquals(2, result.getSaved());
        assertEquals(1, result.getWithErrors());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldSaveOrdersInBatches() {
        StringBuilder csv = new StringBuilder("numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion\n");
        for (int i = 1; i <= 1500; i++) {
            csv.append(String.format("P%04d,CLI-123,2026-08-10,PENDIENTE,ZONA1,false%n", i));
        }

        orderUploadService = new OrderUploadService(
                new CsvParserService(),
                new HashService(),
                orderRepository,
                clientRepository,
                zoneRepository,
                idempotencyRepository,
                500,
                "America/Lima"
        );

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(new HashSet<>());
        when(clientRepository.findAllByIds(any())).thenReturn(createClientsMap());
        when(zoneRepository.findAllByIds(any())).thenReturn(createZonesMap());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv.toString()), "test-key");

        assertEquals(1500, result.getTotalProcessed());
        assertEquals(1500, result.getSaved());

        ArgumentCaptor<List<Order>> captor = ArgumentCaptor.forClass(List.class);
        verify(orderRepository, atLeast(3)).saveAll(captor.capture());
    }

    @Test
    void shouldDetectDuplicatesWithinSameFile() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2026-08-10,PENDIENTE,ZONA1,false
                P001,CLI-456,2026-08-12,ENTREGADO,ZONA5,false
                """;

        when(idempotencyRepository.exists(anyString(), anyString())).thenReturn(false);
        when(orderRepository.findExistingOrderNumbers(any())).thenReturn(new HashSet<>());
        when(clientRepository.findAllByIds(any())).thenReturn(createClientsMap());
        when(zoneRepository.findAllByIds(any())).thenReturn(createZonesMap());

        UploadResult result = orderUploadService.uploadOrders(toInputStream(csv), "test-key");

        assertEquals(2, result.getTotalProcessed());
        assertEquals(1, result.getSaved());
        assertEquals(1, result.getWithErrors());
    }

    private ByteArrayInputStream toInputStream(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    private Map<String, Client> createClientsMap() {
        Map<String, Client> clients = new HashMap<>();
        clients.put("CLI-123", new Client("CLI-123", true));
        clients.put("CLI-456", new Client("CLI-456", true));
        return clients;
    }

    private Map<String, Zone> createZonesMap() {
        Map<String, Zone> zones = new HashMap<>();
        zones.put("ZONA1", new Zone("ZONA1", true));
        zones.put("ZONA3", new Zone("ZONA3", false));
        zones.put("ZONA5", new Zone("ZONA5", true));
        return zones;
    }
}


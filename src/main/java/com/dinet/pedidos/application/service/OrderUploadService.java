package com.dinet.pedidos.application.service;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.domain.model.IdempotencyRecord;
import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.UploadResult;
import com.dinet.pedidos.domain.model.ValidationError;
import com.dinet.pedidos.domain.model.Zone;
import com.dinet.pedidos.domain.port.in.OrderUploadUseCase;
import com.dinet.pedidos.domain.port.out.ClientRepository;
import com.dinet.pedidos.domain.port.out.IdempotencyRepository;
import com.dinet.pedidos.domain.port.out.OrderRepository;
import com.dinet.pedidos.domain.port.out.ZoneRepository;
import com.dinet.pedidos.domain.service.OrderValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderUploadService implements OrderUploadUseCase {

    private static final Logger log = LoggerFactory.getLogger(OrderUploadService.class);

    private final CsvParserService csvParserService;
    private final HashService hashService;
    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final ZoneRepository zoneRepository;
    private final IdempotencyRepository idempotencyRepository;
    private final OrderValidationService validationService;
    private final int batchSize;

    public OrderUploadService(CsvParserService csvParserService,
                              HashService hashService,
                              OrderRepository orderRepository,
                              ClientRepository clientRepository,
                              ZoneRepository zoneRepository,
                              IdempotencyRepository idempotencyRepository,
                              @Value("${app.batch.size:500}") int batchSize,
                              @Value("${app.timezone:America/Lima}") String timezone) {
        this.csvParserService = csvParserService;
        this.hashService = hashService;
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.zoneRepository = zoneRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.batchSize = batchSize;
        this.validationService = new OrderValidationService(ZoneId.of(timezone));
    }

    @Override
    @Transactional
    public UploadResult uploadOrders(InputStream csvFile, String idempotencyKey) {
        UploadResult result = new UploadResult();

        try {
            HashService.HashResult hashResult = hashService.calculateSha256(csvFile);
            String fileHash = hashResult.hash();

            if (idempotencyRepository.exists(idempotencyKey, fileHash)) {
                log.info("File already processed with idempotency key: {} and hash: {}", idempotencyKey, fileHash);
                result.setAlreadyProcessed(true);
                return result;
            }

            List<CsvParserService.ParsedOrder> parsedOrders = csvParserService.parse(
                    hashService.toInputStream(hashResult.content()));

            result.setTotalProcessed(parsedOrders.size());

            processInBatches(parsedOrders, result);

            idempotencyRepository.save(new IdempotencyRecord(idempotencyKey, fileHash));

            log.info("Upload completed. Total: {}, Saved: {}, Errors: {}",
                    result.getTotalProcessed(), result.getSaved(), result.getWithErrors());

        } catch (IOException e) {
            log.error("Error processing file", e);
            throw new RuntimeException("Error processing file", e);
        }

        return result;
    }

    private void processInBatches(List<CsvParserService.ParsedOrder> parsedOrders, UploadResult result) {
        Set<String> allOrderNumbers = parsedOrders.stream()
                .map(po -> po.order().getOrderNumber())
                .filter(on -> on != null && !on.isBlank())
                .collect(Collectors.toSet());

        Set<String> allClientIds = parsedOrders.stream()
                .map(po -> po.order().getClientId())
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet());

        Set<String> allZoneIds = parsedOrders.stream()
                .map(po -> po.order().getZoneId())
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet());

        Set<String> existingOrderNumbers = orderRepository.findExistingOrderNumbers(allOrderNumbers);
        Map<String, Client> clientsMap = clientRepository.findAllByIds(allClientIds);
        Map<String, Zone> zonesMap = zoneRepository.findAllByIds(allZoneIds);

        Set<String> processedOrderNumbers = new HashSet<>();
        List<Order> validOrders = new ArrayList<>();

        for (CsvParserService.ParsedOrder parsedOrder : parsedOrders) {
            Order order = parsedOrder.order();
            int lineNumber = parsedOrder.lineNumber();

            if (!parsedOrder.parseErrors().isEmpty()) {
                parsedOrder.parseErrors().forEach(result::addError);
                continue;
            }

            List<ValidationError> validationErrors = validationService.validate(
                    order, lineNumber, clientsMap, zonesMap, existingOrderNumbers, processedOrderNumbers);

            if (!validationErrors.isEmpty()) {
                validationErrors.forEach(result::addError);
                continue;
            }

            processedOrderNumbers.add(order.getOrderNumber());
            validOrders.add(order);

            if (validOrders.size() >= batchSize) {
                saveBatch(validOrders, result);
            }
        }

        if (!validOrders.isEmpty()) {
            saveBatch(validOrders, result);
        }
    }

    private void saveBatch(List<Order> orders, UploadResult result) {
        log.debug("Saving batch of {} orders", orders.size());
        orderRepository.saveAll(orders);
        result.setSaved(result.getSaved() + orders.size());
        orders.clear();
    }
}


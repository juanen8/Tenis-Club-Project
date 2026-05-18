package com.zaitec.tenisclub.Config;

import java.util.List;

import org.bson.Document;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;

@Component
public class BookingMongoIndexFixConfig {

    private static final String BOOKINGS_COLLECTION = "bookings";
    private static final String EXPECTED_INDEX_NAME = "uq_booking_court_date_time";// Nombre esperado del índice compuesto correcto

    private final MongoTemplate mongoTemplate;// Inyección de MongoTemplate para interactuar con la base de datos MongoDB

    public BookingMongoIndexFixConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void ensureBookingIndexes() {
        MongoCollection<Document> collection = mongoTemplate.getCollection(BOOKINGS_COLLECTION);

        // Eliminar TODOS los índices secundarios (no _id_) para limpiar cualquier índice
        // legacy incorrecto (como unique userEmail que bloquea múltiples reservas por usuario)
        List<String> toDrop = new java.util.ArrayList<>();
        for (Document indexDoc : collection.listIndexes()) {
            String indexName = indexDoc.getString("name");
            if (!"_id_".equals(indexName)) {
                toDrop.add(indexName);
            }
        }
        for (String indexName : toDrop) {
            collection.dropIndex(indexName);
        }

        // Recrear únicamente el índice correcto: unicidad por pista + fecha + hora inicio
        // Esto permite múltiples reservas al mismo usuario en distintas franjas o pistas
        collection.createIndex(
                Indexes.ascending("courtName", "date", "startTime"),
                new IndexOptions().name(EXPECTED_INDEX_NAME).unique(true)
        );
    }
}

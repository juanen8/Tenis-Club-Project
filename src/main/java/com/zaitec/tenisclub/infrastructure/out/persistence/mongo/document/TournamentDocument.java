package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "tournaments")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TournamentDocument {
    @Id
    private String id;
    private String name;
    private String emailParticipant;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer maxParticipants;
    private String type;
    private List<MatchDocument> matches;
    private List<String> participants;
    private List<String> prizes;
    private String status;
}
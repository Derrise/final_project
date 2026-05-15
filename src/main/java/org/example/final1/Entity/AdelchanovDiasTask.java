package org.example.final1.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "tasks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdelchanovDiasTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private String status; // TODO, IN_PROGRESS, DONE

    @Column(nullable = false)
    private String priority; // LOW, MEDIUM, HIGH

    private LocalDate dueDate;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private AdelchanovDiasProject project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private AdelchanovDiasUser assignee;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
    private List<AdelchanovDiasComment> comments;

    @ManyToMany
    @JoinTable(
            name = "task_tags",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<AdelchanovDiasTag> tags;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
    private List<AdelchanovDiasFileAttachment> attachments;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

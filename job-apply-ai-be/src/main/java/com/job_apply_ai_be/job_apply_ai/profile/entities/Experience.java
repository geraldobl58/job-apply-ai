package com.job_apply_ai_be.job_apply_ai.profile.entities;

import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "experience")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Experience {

    private static final DateTimeFormatter MONTH_YEAR =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "location")
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", length = 20)
    private WorkMode workMode;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** Nulo significa emprego atual. */
    @Column(name = "end_date")
    private LocalDate endDate;

    @ElementCollection
    @CollectionTable(
            name = "experience_responsibility",
            joinColumns = @JoinColumn(name = "experience_id")
    )
    @OrderColumn(name = "position")
    @Column(name = "description", nullable = false, length = 1000)
    @BatchSize(size = 20)
    private List<String> responsibilities = new ArrayList<>();

    /** Derivado: nao existe coluna no banco, o valor sai de endDate. */
    @Transient
    public boolean isCurrent() {
        return endDate == null;
    }

    /** Derivado: "Jan 2020 - Present", o formato que o ATS espera ler. */
    @Transient
    public String getDuration() {
        if (startDate == null) {
            return null;
        }
        String end = isCurrent() ? "Present" : MONTH_YEAR.format(endDate);
        return MONTH_YEAR.format(startDate) + " - " + end;
    }
}

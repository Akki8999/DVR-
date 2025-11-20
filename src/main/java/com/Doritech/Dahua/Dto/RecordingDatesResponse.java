package com.Doritech.Dahua.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordingDatesResponse {
    private Set<String> uniqueRecordingDates;
    private int totalDays;
}

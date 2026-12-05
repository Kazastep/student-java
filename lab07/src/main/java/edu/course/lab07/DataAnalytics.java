package edu.course.lab07;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import edu.course.lab05.DataSample;
import edu.course.lab05.SampleStatus;

public class DataAnalytics {

    @DataProcessor 
    public List<DataSample> filterByStatus(List <DataSample> samples, SampleStatus status){
        return samples.stream()
                      .filter(sample -> sample.getStatus() == status)
                      .toList();
    }

    public List<String> normalizedLabels(List <DataSample> samples){
        return samples.stream()
                      .map(sample -> sample.getLabel().strip().toUpperCase())
                      .sorted()
                      .toList();
    }
    
    @DataProcessor 
    public Map<String, Long> countBySource(List<DataSample> samples){
        return samples.stream()
                      .collect(Collectors.groupingBy(
                                sample -> sample.getSource(),
                                Collectors.counting()
                      ));
    }   

    public Optional<DataSample> maxByFeatureCount(List <DataSample> samples){
        return samples.stream()
                      .max(Comparator.comparingInt(sample -> sample.getFeatureCount()));
    }

    public List<DataSample> sortedSamples(List<DataSample> samples){
        return samples.stream()
                      .sorted(Comparator.comparingInt((DataSample sample) -> sample.getFeatureCount())
                                        .thenComparing(sample -> sample.getId()))
                      .toList();
    }

    public List<String> topN(List<DataSample> samples, int top){
        Map<String, Long> counts = countBySource(samples);
        return counts.entrySet().stream()
                                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                                .limit(top)
                                .map(count -> count.getKey())
                                .toList();
    }

    public List<DataSample> flatMapFromLists(List<List<DataSample>>listSamples){
        return listSamples.stream()
                          .flatMap(list -> list.stream())
                          .toList();
    }
}

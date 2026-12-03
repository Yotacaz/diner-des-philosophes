package fr.jee.philosopher_service.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.Getter;

@Component
@Getter
public class PhilosopherProperties {
    @Value("${PHILOSOPHERS:platon,descartes,kant,spinoza,aristote}")
    List<String> names;

    @Value("${PHILOSOPHER_INDEX:0}")
    int index;

    public String getThisPhilosopherName() {
        return names.get(index);
    }

    public int getTotalNumberOfPhilosophers() {
        return names.size();
    }

    public int getIndexOfNeighourOnTheRight() {
        return index + 1 % getTotalNumberOfPhilosophers();
    }
}

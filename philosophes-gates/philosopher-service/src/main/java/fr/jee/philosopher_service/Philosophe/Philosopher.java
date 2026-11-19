package fr.jee.philosopher_service.Philosophe;

import com.fasterxml.jackson.annotation.JsonValue;

public class Philosopher {
    private final String name;
    private State state;

    public Philosopher(String name,State state){
        this.name = name;
        this.state = state;
    }

    public State nextState(){
        state = state.next();
        return state; 
    }

    public State getState(){
        return state;
    }

    @JsonValue 
    public String getName(){
        return name;
    }
}

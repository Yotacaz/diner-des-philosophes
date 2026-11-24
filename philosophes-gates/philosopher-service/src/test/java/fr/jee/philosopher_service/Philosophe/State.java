package fr.jee.philosopher_service.Philosophe;


public enum State {
    THINKING {
        @Override
        public State next() {
            return HUNGRY;
        }
    },
    HUNGRY {
        @Override
        public State next() {
            return EATING;
        }
    },
    EATING {
        @Override
        public State next() {
            return THINKING;
        }
    };

    public abstract State next();
}

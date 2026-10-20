package speed.model;

import speed.exception.InvalidTaskException;

public class Assignment extends Task {

    public Assignment(String title) throws InvalidTaskException {
        super(title);
    }

    public void submitAssignment() {
        System.out.println(getTitle() + " assignment submitted");
    }

    @Override
    public String calculatePriority() {
        return "HIGH";
    }
}


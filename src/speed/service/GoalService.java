package speed.service;

import speed.model.Goal;
import speed.repository.GoalRepository;

import java.sql.SQLException;
import java.util.List;

/** Coordinates goal persistence for a specific student. */
public class GoalService {
    private final GoalRepository goals;

    public GoalService() { this(new GoalRepository()); }

    public GoalService(GoalRepository goals) { this.goals = goals; }

    public long add(long studentId, Goal goal) throws SQLException { return goals.insert(studentId, goal); }
    public List<Goal> getForStudent(long studentId) throws SQLException { return goals.findAllByStudentId(studentId); }
    public boolean update(long studentId, Goal goal) throws SQLException { return goals.update(studentId, goal); }
    public boolean delete(long studentId, long goalId) throws SQLException { return goals.delete(studentId, goalId); }
}

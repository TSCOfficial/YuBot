package ch.frily.yubot.service.absence.repository;

import ch.frily.yubot.database.DatabaseQuery;
import ch.frily.yubot.database.EntityMapper;
import ch.frily.yubot.database.IRepository;
import ch.frily.yubot.database.Table;
import ch.frily.yubot.exception.NotFoundException;
import ch.frily.yubot.service.absence.entity.Absence;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Member;

import javax.annotation.Nullable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
public class AbsenceRepository implements IRepository {

    @Override
    public Table getTable() {
        return Table.ABSENCE;
    }

    /**
     * Get all absences grouped together for each day
     * @return a map of all absences grouped by day
     * @throws SQLException Database failure
     */
    public static Map<LocalDate, List<Absence>> getAbsencesPerDay() throws SQLException {
        return groupByDay(getAbsences());
    }

    /**
     * Get all absences grouped together for each day for a specific member
     * @param forMember the member to get the absences from
     * @return a map of the absences of a member, grouped by day
     * @throws SQLException Database failure
     */
    public static Map<LocalDate, List<Absence>> getAbsencesPerDay(@Nullable Member forMember) throws SQLException {
        return groupByDay(getAbsences(forMember));
    }

    /**
     * Get all absences
     * @return all raw, existing absences
     * @throws SQLException Database failure
     */
    public static List<Absence> getAbsences() throws SQLException {
        return getAbsences(null);
    }

    /**
     * Get all absences for a specific member
     * @param forMember the member to get the absences from
     * @return raw absence list of a member
     * @throws SQLException Database failure
     */
    public static List<Absence> getAbsences(@Nullable Member forMember) throws SQLException {
        List<Absence> absences = new ArrayList<>();

        DatabaseQuery query = new DatabaseQuery(Table.ABSENCE);
        query.select();
        if (forMember != null) {
            query.where(Table.AbsenceColumn.MEMBER_ID, DatabaseQuery.Operator.EQUALS, forMember.getId());
        }
        query.where(Table.AbsenceColumn.END_DATETIME, DatabaseQuery.Operator.GREATER_OR_EQUAL, LocalDateTime.now());

        ResultSet rs = query.executeDataQuery();
        return EntityMapper.build(rs, Absence.class);
    }

    /**
     * Get an absence by its id
     * @param id the id of the absence to get
     * @return the absence matching the given id
     * @throws SQLException Database failure
     * @throws ch.frily.yubot.exception.NotFoundException Absence not found
     */
    public static Absence getAbsenceById(int id) throws SQLException, NotFoundException {
        DatabaseQuery query = new DatabaseQuery(Table.ABSENCE);
        query.select();
        query.where(Table.AbsenceColumn.ID, DatabaseQuery.Operator.EQUALS, id);
        ResultSet rs = query.executeDataQuery();
        return EntityMapper.build(rs, Absence.class).getFirst();
    }

    /**
     * Get the absences for a given date span
     * @param startDateTimeSearch when to start search span
     * @param endDateTimeSearch when to end the search span
     * @return a list of absences that start or end during the given search span
     * @throws SQLException database failure
     */
    public static List<Absence> getAbsencesByDateSpan(LocalDateTime startDateTimeSearch, LocalDateTime endDateTimeSearch) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.ABSENCE);
        query.select();
        query.where(Table.AbsenceColumn.START_DATETIME, DatabaseQuery.Operator.LESS_OR_EQUAL, endDateTimeSearch);
        query.where(Table.AbsenceColumn.END_DATETIME, DatabaseQuery.Operator.GREATER_OR_EQUAL, startDateTimeSearch);

        ResultSet rs = query.executeDataQuery();

        return EntityMapper.build(rs, Absence.class);
    }

    public static List<Absence> getAbsencesByMemberAndDateSpan(Member member, LocalDateTime startDateTimeSearch, LocalDateTime endDateTimeSearch) throws SQLException {
        return getAbsencesByDateSpan(startDateTimeSearch, endDateTimeSearch).stream().filter(absence -> absence.getMember().getId().equals(member.getId())).toList();
    }

    /**
     * Create an absence
     * @param absence the absence to create
     * @throws SQLException Database failure
     */
    private static void createAbsence(Absence absence) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.ABSENCE);
        query.insert(Table.AbsenceColumn.MEMBER_ID, absence.getMember().getId());
        query.insert(Table.AbsenceColumn.START_DATETIME, absence.getStartDatetime());
        query.insert(Table.AbsenceColumn.END_DATETIME, absence.getEndDatetime());
        query.insert(Table.AbsenceColumn.TYPE, absence.getType().name());
        query.insert(Table.AbsenceColumn.REASON, absence.getReason());
        query.insert(Table.AbsenceColumn.SEND_NOTICE, absence.isSendNotice());

        query.executeQuery();
    }

    /**
     * Update an absence
     * @param absence the absence to update
     * @throws SQLException Database failure
     */
    private static void updateAbsence(Absence absence) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.ABSENCE);
        query.update(Table.AbsenceColumn.START_DATETIME, absence.getStartDatetime());
        query.update(Table.AbsenceColumn.END_DATETIME, absence.getEndDatetime());
        query.update(Table.AbsenceColumn.TYPE, absence.getType().name());
        query.update(Table.AbsenceColumn.REASON, absence.getReason());
        query.update(Table.AbsenceColumn.SEND_NOTICE, absence.isSendNotice());
        query.update(Table.AbsenceColumn.UPDATED_AT, LocalDateTime.now());
        query.where(Table.AbsenceColumn.ID, DatabaseQuery.Operator.EQUALS, absence.getId());

        query.executeQuery();
    }

    /**
     * Delete an absence
     * @param absenceId the id of the absence to delete
     * @throws SQLException Database failure
     */
    public static void deleteAbsenceById(int absenceId) throws SQLException {
        DatabaseQuery query = new DatabaseQuery(Table.ABSENCE);
        query.delete();
        query.where(Table.AbsenceColumn.ID, DatabaseQuery.Operator.EQUALS, absenceId);
        query.executeQuery();
    }

    /**
     * Create or update an absence
     * <p>
     *     Whether the given absence should be created or overwrite an existing one depends if the absence has an id
     * </p>
     * @param absence the absence to upsert
     * @throws SQLException Database failure
     */
    public static void upsertAbsence(Absence absence) throws SQLException {
        if (absence.getId() == null) {
            createAbsence(absence);
        } else {
            updateAbsence(absence);
        }
    }

    /**
     * Split every absence into day-absences and group them by their day
     * @param absences The absences to convert - may contain absences spanning multiple days
     * @return The day-absences of each day, sorted by day and by start time within a day
     */
    public static Map<LocalDate, List<Absence>> groupByDay(List<Absence> absences) {
        Map<LocalDate, List<Absence>> groupedAbsences = new TreeMap<>();

        absences.stream()
                .flatMap(absence -> splitIntoDayAbsences(absence).stream())
                .sorted(Comparator.comparing(Absence::getStartDatetime))
                .forEach(dayAbsence -> {
                    if (!dayAbsence.getStartDatetime().toLocalDate().isBefore(LocalDate.now())) { // only add the ones that are today or in the future (-> not before today)
                        groupedAbsences
                                .computeIfAbsent(dayAbsence.getStartDatetime().toLocalDate(), day -> new ArrayList<>())
                                .add(dayAbsence);
                    }
                });
        return groupedAbsences;
    }

    /**
     * Convert an absence into one absence per day for multi-day absences
     * <p></p>
     * The original start- and end-time are kept on the first and the last day, every day in between
     * covers the whole day. A single-day absence is returned unchanged
     * @param absence The absence to split
     * @return One day-absence per covered day, empty if the absence ends before it starts
     */
    private static List<Absence> splitIntoDayAbsences(Absence absence) {
        List<Absence> splitAbsences = new ArrayList<>();

        LocalDate firstDay = absence.getStartDatetime().toLocalDate();
        LocalDate lastDay = absence.getEndDatetime().toLocalDate();

        for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
            LocalDateTime fromDateTime = day.equals(firstDay) ? absence.getStartDatetime() : day.atStartOfDay();
            LocalDateTime toDateTime = day.equals(lastDay) ? absence.getEndDatetime() : day.atTime(LocalTime.MAX);

            splitAbsences.add(new Absence(
                    absence.getId(),
                    absence.getMember(),
                    fromDateTime,
                    toDateTime,
                    absence.getType(),
                    absence.getReason(),
                    absence.isSendNotice(),
                    absence.getCreatedAt(),
                    absence.getUpdatedAt()
            ));
        }

        return splitAbsences;
    }
}

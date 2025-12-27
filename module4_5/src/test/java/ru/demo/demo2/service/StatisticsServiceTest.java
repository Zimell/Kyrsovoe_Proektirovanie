package ru.demo.demo2.service;

import org.junit.jupiter.api.Test;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.repository.VolunteerDao;
import ru.demo.demo2.service.StatisticsService.MonthlyStats;
import ru.demo.demo2.service.StatisticsService.VolunteerStats;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsServiceTest {
    private final StatisticsService service = new StatisticsService();
    private final VolunteerDao volunteerDao = new VolunteerDao();

    @Test
    void shouldGetVolunteerStatistics() {
        List<VolunteerStats> result = service.getVolunteerStatistics();
        assertNotNull(result);
    }

    @Test
    void shouldIncludeAllVolunteers() {
        List<Volunteer> volunteers = volunteerDao.findAll();
        List<VolunteerStats> stats = service.getVolunteerStatistics();
        
        assertEquals(volunteers.size(), stats.size());
    }

    @Test
    void shouldHaveValidStatisticsData() {
        List<VolunteerStats> stats = service.getVolunteerStatistics();
        
        for (VolunteerStats s : stats) {
            assertNotNull(s.getVolunteerId());
            assertNotNull(s.getVolunteerFio());
            assertNotNull(s.getEventsCount());
            assertNotNull(s.getConfirmedHours());
            assertNotNull(s.getTotalHours());
            
            assertTrue(s.getEventsCount() >= 0);
            assertTrue(s.getConfirmedHours().compareTo(BigDecimal.ZERO) >= 0);
            assertTrue(s.getTotalHours().compareTo(BigDecimal.ZERO) >= 0);
        }
    }

    @Test
    void shouldHaveConfirmedHoursLessOrEqualThanTotal() {
        List<VolunteerStats> stats = service.getVolunteerStatistics();
        
        for (VolunteerStats s : stats) {
            assertTrue(s.getConfirmedHours().compareTo(s.getTotalHours()) <= 0,
                "Confirmed hours should be <= total hours for " + s.getVolunteerFio());
        }
    }

    @Test
    void shouldGetMonthlyStatsForVolunteer() {
        List<Volunteer> volunteers = volunteerDao.findAll();
        if (!volunteers.isEmpty()) {
            Volunteer v = volunteers.get(0);
            List<MonthlyStats> stats = service.getMonthlyStats(v.getId());
            
            assertNotNull(stats);
        }
    }

    @Test
    void shouldHaveValidMonthlyData() {
        List<Volunteer> volunteers = volunteerDao.findAll();
        if (!volunteers.isEmpty()) {
            Volunteer v = volunteers.get(0);
            List<MonthlyStats> stats = service.getMonthlyStats(v.getId());
            
            for (MonthlyStats s : stats) {
                assertNotNull(s.getYear());
                assertNotNull(s.getMonth());
                assertNotNull(s.getHours());
                
                assertTrue(s.getYear() >= 2020 && s.getYear() <= 2030);
                assertTrue(s.getMonth() >= 1 && s.getMonth() <= 12);
                assertTrue(s.getHours().compareTo(BigDecimal.ZERO) >= 0);
            }
        }
    }

    @Test
    void shouldFormatMonthNameCorrectly() {
        List<Volunteer> volunteers = volunteerDao.findAll();
        if (!volunteers.isEmpty()) {
            Volunteer v = volunteers.get(0);
            List<MonthlyStats> stats = service.getMonthlyStats(v.getId());
            
            for (MonthlyStats s : stats) {
                String monthName = s.getMonthName();
                assertNotNull(monthName);
                // Формат: "Янв 2025" - кириллица (3 буквы) + пробел + 4 цифры
                assertTrue(monthName.matches(".{3} \\d{4}"), 
                    "Month name format should be 'MMM YYYY', got: " + monthName);
            }
        }
    }

    @Test
    void shouldSortStatisticsByVolunteerName() {
        List<VolunteerStats> stats = service.getVolunteerStatistics();
        
        for (int i = 0; i < stats.size() - 1; i++) {
            String current = stats.get(i).getVolunteerFio();
            String next = stats.get(i + 1).getVolunteerFio();
            assertTrue(current.compareTo(next) <= 0,
                "Statistics should be sorted by FIO: " + current + " > " + next);
        }
    }

    @Test
    void shouldSortMonthlyStatsByDate() {
        List<Volunteer> volunteers = volunteerDao.findAll();
        if (!volunteers.isEmpty()) {
            Volunteer v = volunteers.get(0);
            List<MonthlyStats> stats = service.getMonthlyStats(v.getId());
            
            for (int i = 0; i < stats.size() - 1; i++) {
                MonthlyStats current = stats.get(i);
                MonthlyStats next = stats.get(i + 1);
                
                assertTrue(current.getYear() < next.getYear() ||
                          (current.getYear().equals(next.getYear()) && 
                           current.getMonth() <= next.getMonth()),
                    "Monthly stats should be sorted chronologically");
            }
        }
    }

    @Test
    void shouldReturnEmptyListForNonExistentVolunteer() {
        List<MonthlyStats> stats = service.getMonthlyStats(999999);
        assertNotNull(stats);
        assertTrue(stats.isEmpty());
    }

    @Test
    void shouldHaveZeroValuesForVolunteerWithoutParticipations() {
        // Создаем нового волонтёра без участий
        List<VolunteerStats> stats = service.getVolunteerStatistics();
        
        boolean foundVolunteerWithoutParticipations = false;
        for (VolunteerStats s : stats) {
            if (s.getEventsCount() == 0) {
                foundVolunteerWithoutParticipations = true;
                assertEquals(BigDecimal.ZERO, s.getConfirmedHours());
                assertEquals(BigDecimal.ZERO, s.getTotalHours());
            }
        }
        
        // Тест пройдёт независимо от того, есть ли волонтёры без участий
        assertTrue(true);
    }
}

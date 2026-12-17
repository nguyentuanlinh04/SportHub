package fpoly.duan1.sporthub_new.utils;

import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;

import fpoly.duan1.sporthub_new.R;
import fpoly.duan1.sporthub_new.model.MatchTeam;

public class MatchRepository {

    private static MatchRepository instance;
    private final List<MatchTeam> matchTeamList = new ArrayList<>();

    private MatchRepository() {
        initSampleData();
    }

    public static synchronized MatchRepository getInstance() {
        if (instance == null) {
            instance = new MatchRepository();
        }
        return instance;
    }

    private void initSampleData() {
        matchTeamList.clear();

        // Item 1
        matchTeamList.add(new MatchTeam(
                "m1",
                "FC Cầu Giấy United",
                "Hoàng Nam",
                "1,2 km",
                "Khá",
                "T4 · 19:00",
                "Sân 7",
                "50 / 50",
                "FC",
                R.drawable.bg_team_avatar_green,
                R.drawable.bg_skill_badge_orange,
                Color.parseColor("#8F5300"),
                "APPROVED"
        ));

        // Item 2
        matchTeamList.add(new MatchTeam(
                "m2",
                "Thăng Long Rangers",
                "Minh Đức",
                "2,6 km",
                "Trung bình",
                "T6 · 20:00",
                "Sân 5",
                "Thua trả",
                "TL",
                R.drawable.bg_team_avatar_green,
                R.drawable.bg_skill_badge_green,
                Color.parseColor("#0A6A3A"),
                "APPROVED"
        ));

        // Item 3
        matchTeamList.add(new MatchTeam(
                "m3",
                "Mai Dịch Old Boys",
                "Tuấn Anh",
                "3,5 km",
                "Phong trào",
                "T7 · 18:30",
                "Sân 7",
                "50 / 50",
                "MD",
                R.drawable.bg_team_avatar_green,
                R.drawable.bg_skill_badge_green,
                Color.parseColor("#0A6A3A"),
                "APPROVED"
        ));
    }

    public List<MatchTeam> getMatches() {
        return matchTeamList;
    }

    public List<MatchTeam> getApprovedMatches() {
        List<MatchTeam> approved = new ArrayList<>();
        for (MatchTeam m : matchTeamList) {
            if ("APPROVED".equalsIgnoreCase(m.getStatus())) {
                approved.add(m);
            }
        }
        return approved;
    }

    public List<MatchTeam> getPendingMatches() {
        List<MatchTeam> pending = new ArrayList<>();
        for (MatchTeam m : matchTeamList) {
            if ("PENDING".equalsIgnoreCase(m.getStatus())) {
                pending.add(m);
            }
        }
        return pending;
    }

    public void updateMatchStatus(String id, String newStatus) {
        if (id == null) return;
        for (MatchTeam m : matchTeamList) {
            if (id.equals(m.getId())) {
                m.setStatus(newStatus);
                break;
            }
        }
    }

    public void addMatch(MatchTeam match) {
        updateOrAddMatch(match);
    }

    public void updateOrAddMatch(MatchTeam match) {
        if (match == null || match.getId() == null) return;
        boolean found = false;
        for (int i = 0; i < matchTeamList.size(); i++) {
            if (match.getId().equals(matchTeamList.get(i).getId())) {
                matchTeamList.set(i, match);
                found = true;
                break;
            }
        }
        if (!found) {
            matchTeamList.add(0, match);
        }
    }
}

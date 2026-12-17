package fpoly.duan1.sporthub_new.helper;

import android.graphics.Color;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import fpoly.duan1.sporthub_new.R;
import fpoly.duan1.sporthub_new.model.MatchTeam;
import fpoly.duan1.sporthub_new.utils.MatchRepository;

public class FirebaseMatchHelper {

    private static boolean isInitialized = false;

    public interface OnMatchesLoadedListener {
        void onLoaded(List<MatchTeam> matches);
    }

    public interface OnActionListener {
        void onSuccess(String message);
        void onError(String error);
    }

    private static DatabaseReference getMatchesRef() {
        try {
            return FirebaseDatabase.getInstance("https://sporthub-4293d-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("matchmaking_posts");
        } catch (Exception e) {
            try {
                return FirebaseDatabase.getInstance().getReference("matchmaking_posts");
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public static MatchTeam parseMatchTeam(DataSnapshot child) {
        if (child == null || !child.exists()) return null;
        try {
            MatchTeam m = new MatchTeam();
            String id = child.child("id").getValue(String.class);
            if (id == null || id.isEmpty()) id = child.getKey();
            m.setId(id != null ? id : "match_" + System.currentTimeMillis());

            m.setTeamName(child.child("teamName").getValue(String.class));
            m.setCaptainName(child.child("captainName").getValue(String.class));
            m.setDistance(child.child("distance").getValue(String.class));
            m.setLevelText(child.child("levelText").getValue(String.class));
            m.setTimeText(child.child("timeText").getValue(String.class));
            m.setPitchType(child.child("pitchType").getValue(String.class));
            m.setSplitFee(child.child("splitFee").getValue(String.class));
            m.setAvatarText(child.child("avatarText").getValue(String.class));

            Integer avBg = child.child("avatarBgRes").getValue(Integer.class);
            m.setAvatarBgRes(avBg != null ? avBg : R.drawable.bg_team_avatar_green);

            Integer lvBg = child.child("levelBgRes").getValue(Integer.class);
            m.setLevelBgRes(lvBg != null ? lvBg : R.drawable.bg_skill_badge_orange);

            Integer lvColor = child.child("levelTextColor").getValue(Integer.class);
            m.setLevelTextColor(lvColor != null ? lvColor : Color.parseColor("#8F5300"));

            String status = child.child("status").getValue(String.class);
            m.setStatus(status != null ? status : "APPROVED");

            return m;
        } catch (Exception e) {
            return null;
        }
    }

    public static void createMatchPost(MatchTeam match, OnActionListener listener) {
        if (match == null) {
            if (listener != null) listener.onError("Bài đăng không hợp lệ!");
            return;
        }

        if (match.getId() == null || match.getId().isEmpty()) {
            match.setId("m_" + System.currentTimeMillis());
        }

        MatchRepository.getInstance().addMatch(match);

        DatabaseReference ref = getMatchesRef();
        try {
            FirebaseFirestore.getInstance().collection("matchmaking_posts").document(match.getId()).set(match);
        } catch (Exception ignored) {
        }

        if (ref != null) {
            ref.child(match.getId()).setValue(match)
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess("Đã đăng bài thành công lên Firebase!");
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError("Lỗi lưu Firebase: " + e.getMessage());
                    });
        } else {
            if (listener != null) listener.onSuccess("Đã lưu bài đăng!");
        }
    }

    public static void updateMatchStatus(String matchId, String newStatus, OnActionListener listener) {
        if (matchId == null || matchId.isEmpty()) return;

        MatchRepository.getInstance().updateMatchStatus(matchId, newStatus);

        DatabaseReference ref = getMatchesRef();
        try {
            FirebaseFirestore.getInstance().collection("matchmaking_posts").document(matchId).update("status", newStatus);
        } catch (Exception ignored) {
        }

        if (ref != null) {
            ref.child(matchId).child("status").setValue(newStatus)
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess("Đã cập nhật trạng thái bài đăng!");
                    });
        } else {
            if (listener != null) listener.onSuccess("Đã cập nhật trạng thái!");
        }
    }

    public static void getLiveMatches(OnMatchesLoadedListener listener) {
        initDefaultMatchesOnFirebase();
        DatabaseReference ref = getMatchesRef();

        if (ref == null) {
            if (listener != null) listener.onLoaded(MatchRepository.getInstance().getMatches());
            return;
        }

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<MatchTeam> list = new ArrayList<>();
                if (snapshot.exists() && snapshot.getChildrenCount() > 0) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        MatchTeam m = parseMatchTeam(child);
                        if (m != null) {
                            list.add(m);
                            MatchRepository.getInstance().updateOrAddMatch(m);
                        }
                    }
                } else {
                    list = MatchRepository.getInstance().getMatches();
                }
                if (listener != null) listener.onLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (listener != null) listener.onLoaded(MatchRepository.getInstance().getMatches());
            }
        });
    }

    private static void initDefaultMatchesOnFirebase() {
        if (isInitialized) return;
        isInitialized = true;

        DatabaseReference ref = getMatchesRef();
        if (ref == null) return;

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists() || snapshot.getChildrenCount() == 0) {
                    List<MatchTeam> defaultMatches = MatchRepository.getInstance().getMatches();
                    for (MatchTeam m : defaultMatches) {
                        ref.child(m.getId()).setValue(m);
                        try {
                            FirebaseFirestore.getInstance().collection("matchmaking_posts").document(m.getId()).set(m);
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}

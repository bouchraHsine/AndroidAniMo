package com.example.animo;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessagesListActivity extends AppCompatActivity
        implements ConversationAdapter.OnConversationClickListener {

    private static final String TAG = "MessagesListActivity";
    private RecyclerView conversationsRecyclerView;
    private ConversationAdapter adapter;
    private List<Conversation> conversationList;
    private LinearLayout emptyView;
    private ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages_list);

        conversationsRecyclerView = findViewById(R.id.conversationsRecyclerView);
        emptyView = findViewById(R.id.emptyView);

        conversationList = new ArrayList<>();
        adapter = new ConversationAdapter(conversationList, this);
        conversationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        conversationsRecyclerView.setAdapter(adapter);

        loadConversations();
    }

    private void loadConversations() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference convRef = FirebaseDatabase.getInstance()
                .getReference("conversations");

        Query query = convRef.orderByChild("participants/" + currentUserId)
                .equalTo(true);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                conversationList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Conversation conversation = dataSnapshot.getValue(Conversation.class);
                    if (conversation != null) {
                        conversation.setId(dataSnapshot.getKey());
                        String otherUserId = getOtherParticipant(conversation.getParticipants(), currentUserId);
                        fetchUserName(otherUserId, conversation);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error loading conversations: " + error.getMessage());
            }
        });
    }

    private String getOtherParticipant(Map<String, Boolean> participants, String currentUserId) {
        for (String participantId : participants.keySet()) {
            if (!participantId.equals(currentUserId)) {
                return participantId;
            }
        }
        return null;
    }

    private void fetchUserName(String userId, Conversation conversation) {
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("formulaires")
                .child(userId)
                .child("prenom");

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    conversation.setOtherUserName(snapshot.getValue(String.class));
                } else {
                    conversation.setOtherUserName("Utilisateur");
                }
                conversationList.add(conversation);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching username: " + error.getMessage());
            }
        });
    }

    @Override
    public void onConversationClick(Conversation conversation) {
        // Afficher un indicateur de chargement
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Chargement de la conversation...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String otherUserId = getOtherParticipant(conversation.getParticipants(), currentUserId);

        // Vérifier que nous avons toutes les données nécessaires
        if (otherUserId == null || conversation.getId() == null) {
            progressDialog.dismiss();
            Toast.makeText(this, "Erreur: Données manquantes", Toast.LENGTH_SHORT).show();
            return;
        }

        // Créer l'Intent seulement après avoir vérifié les données
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("conversationId", conversation.getId());
        intent.putExtra("otherUserId", otherUserId);
        intent.putExtra("otherUserName", conversation.getOtherUserName());

        // Démarrer l'activité avec un délai minimal
        new Handler().postDelayed(() -> {
            progressDialog.dismiss();
            startActivity(intent);
        }, 500); // Délai réduit à 500ms
    }
}
package com.example.animo;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private static final String TAG = "ChatActivity";

    // UI Components
    private RecyclerView recyclerView;
    private EditText messageInput;
    private ImageButton sendButton;
    private TextView chatTitle;
    private ProgressDialog progressDialog;

    // Adapter
    private MessageAdapter messageAdapter;
    private List<Message> messageList;

    // Firebase
    private DatabaseReference messagesRef;
    private String currentUserId;
    private String conversationId;
    private String otherUserId;
    private String otherUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Show loading dialog immediately
        showLoadingDialog();

        // Initialize views
        initViews();

        // Check intent data
        if (!checkIntentData()) {
            progressDialog.dismiss();
            finish();
            return;
        }

        // Setup toolbar
        setupToolbar();

        // Initialize Firebase
        initFirebase();

        // Setup RecyclerView
        setupRecyclerView();

        // Load messages
        loadMessages();

        // Setup listeners
        setupListeners();
    }

    private void showLoadingDialog() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Chargement de la conversation...");
        progressDialog.setCancelable(false);
        progressDialog.show();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewMessages);
        messageInput = findViewById(R.id.etMessageInput);
        sendButton = findViewById(R.id.btnSend);
        chatTitle = findViewById(R.id.tvChatTitle);
    }

    private boolean checkIntentData() {
        Intent intent = getIntent();
        conversationId = intent.getStringExtra("conversationId");
        otherUserId = intent.getStringExtra("otherUserId");
        otherUserName = intent.getStringExtra("otherUserName");

        if (conversationId == null || otherUserId == null) {
            Toast.makeText(this, "Erreur: données de conversation manquantes", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Missing conversation data");
            return false;
        }
        return true;
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(otherUserName != null ? otherUserName : "Chat");
        }
    }

    private void initFirebase() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Non connecté", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = user.getUid();

        messagesRef = FirebaseDatabase.getInstance()
                .getReference("conversations")
                .child(conversationId)
                .child("messages");
    }

    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList, currentUserId);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(messageAdapter);

        // Ajout d'un padding en bas pour éviter que les messages ne soient cachés par le champ de saisie
        recyclerView.setPadding(0, 0, 0, (int) (48 * getResources().getDisplayMetrics().density));
        recyclerView.setClipToPadding(false);
    }

    private void loadMessages() {
        messagesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Message message = dataSnapshot.getValue(Message.class);
                    if (message != null) {
                        messageList.add(message);
                    }
                }
                messageAdapter.notifyDataSetChanged();
                scrollToBottom();

                // Dismiss loading only when data is ready
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to load messages: " + error.getMessage());
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                Toast.makeText(ChatActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupListeners() {
        sendButton.setOnClickListener(v -> sendMessage());

        // Optionnel: Permettre d'envoyer le message avec le bouton "Entrée" du clavier
        messageInput.setOnEditorActionListener((v, actionId, event) -> {
            sendMessage();
            return true;
        });
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        String messageId = messagesRef.push().getKey();
        if (messageId == null) return;

        Message message = new Message(
                messageId,
                currentUserId,
                otherUserId,
                text,
                System.currentTimeMillis(),
                FirebaseAuth.getInstance().getCurrentUser().getDisplayName()
        );

        messagesRef.child(messageId).setValue(message)
                .addOnSuccessListener(aVoid -> {
                    messageInput.setText("");
                    updateConversation(text);
                    scrollToBottom();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Échec d'envoi", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateConversation(String lastMessage) {
        DatabaseReference convRef = FirebaseDatabase.getInstance()
                .getReference("conversations")
                .child(conversationId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("lastMessage", lastMessage);
        updates.put("lastMessageTime", System.currentTimeMillis());
        updates.put("lastMessageSender", currentUserId);

        // Initialize participants if new conversation
        updates.put("participants/" + currentUserId, true);
        updates.put("participants/" + otherUserId, true);

        convRef.updateChildren(updates);
    }

    private void scrollToBottom() {
        if (!messageList.isEmpty()) {
            recyclerView.postDelayed(() -> {
                recyclerView.smoothScrollToPosition(messageList.size() - 1);
                // Optionnel: forcer le scroll si smooth scroll ne fonctionne pas
                recyclerView.scrollToPosition(messageList.size() - 1);
            }, 100);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
        super.onDestroy();
    }
}
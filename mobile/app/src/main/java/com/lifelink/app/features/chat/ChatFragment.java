package com.lifelink.app.features.chat;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.lifelink.app.R;
import com.lifelink.app.features.chat.api.ChatApiService;
import com.lifelink.app.features.chat.dto.ConversationDTO;
import com.lifelink.app.features.chat.dto.ConversationRequestDTO;
import com.lifelink.app.features.chat.dto.MessageDTO;
import com.lifelink.app.features.chat.dto.MessageRequestDTO;
import com.lifelink.app.features.chat.repository.ChatRepository;
import com.lifelink.app.models.Role;
import com.lifelink.app.models.User;
import com.lifelink.app.network.services.UserApiService;
import com.lifelink.app.session.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ChatFragment extends Fragment {
    private static final String TAG = "LifeLinkChat";
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private MessageAdapter adapter;
    private ChatRepository chatRepository;
    private SessionManager sessionManager;
    private Long conversationId;
    private Long hospitalId;
    private String hospitalName;
    private String senderRole;
    private String receiverName;
    private Handler handler = new Handler(Looper.getMainLooper());
    private EditText editTextMessage;
    private ImageButton buttonSend;
    private List<MessageDTO> messages = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);
        Log.d(TAG, "ChatFragment created");
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout_chat);
        recyclerView = view.findViewById(R.id.recycler_view_chat);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        editTextMessage = view.findViewById(R.id.edit_text_message);
        buttonSend = view.findViewById(R.id.button_send);
        sessionManager = new SessionManager(requireContext());
        Role userRole = sessionManager.getCurrentUserRole();
        senderRole = userRole == Role.USER ? "user" : "hospital";
        chatRepository = new ChatRepository(
            new Retrofit.Builder()
                .baseUrl("http://192.168.1.5:8888")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ChatApiService.class)
        );
        if (getArguments() != null) {
            Log.d(TAG, "Arguments found in ChatFragment");
            if (getArguments().containsKey("conversationId")) {
                conversationId = getArguments().getLong("conversationId");
                Log.d(TAG, "Got conversationId: " + conversationId);
            }
            if (getArguments().containsKey("hospitalId")) {
                hospitalId = getArguments().getLong("hospitalId");
                Log.d(TAG, "Got hospitalId: " + hospitalId);
            }
            if (getArguments().containsKey("hospitalName")) {
                hospitalName = getArguments().getString("hospitalName");
                Log.d(TAG, "Got hospitalName: " + hospitalName);
            }
            if (getArguments().containsKey("receiverName")) {
                receiverName = getArguments().getString("receiverName");
            } else if (hospitalName != null) {
                receiverName = hospitalName;
            }
        } else {
            Log.d(TAG, "No arguments in ChatFragment");
        }
        adapter = new MessageAdapter(messages, senderRole);
        recyclerView.setAdapter(adapter);
        // Show a message if there are no messages after loading
        swipeRefreshLayout.setOnRefreshListener(() -> {
            Log.d(TAG, "Manual swipe-to-refresh triggered");
            loadMessages();
            fetchAllChatUsersForCurrentUser();
        });
        buttonSend.setOnClickListener(v -> sendMessage());
        if (conversationId != null) {
            loadMessages();
        } else if (hospitalId != null) {
            findOrCreateConversation();
        }
        // Show empty state if no messages
        view.postDelayed(() -> {
            if (messages.isEmpty()) {
                Log.d(TAG, "No messages yet. Start the conversation!");
            }
        }, 1000);
        TextView chatHeaderName = view.findViewById(R.id.chat_header_name);
        ImageButton buttonChatBack = view.findViewById(R.id.button_chat_back);
        String currentUserRole = sessionManager.getCurrentUserRole() != null ? sessionManager.getCurrentUserRole().name().toLowerCase() : "user";
        Long otherUserId = hospitalId;
        if (receiverName != null) {
            chatHeaderName.setText(receiverName);
        } else if ("user".equalsIgnoreCase(currentUserRole)) {
            chatHeaderName.setText("Hospital " + (otherUserId != null ? otherUserId : ""));
        } else if ("hospital".equalsIgnoreCase(currentUserRole)) {
            chatHeaderName.setText("User " + (otherUserId != null ? otherUserId : ""));
        } else {
            chatHeaderName.setText("Chat");
        }
        buttonChatBack.setOnClickListener(v -> requireActivity().onBackPressed());
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Hide keyboard if open
                InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if (imm != null && getView() != null) {
                    imm.hideSoftInputFromWindow(getView().getWindowToken(), 0);
                }
                setEnabled(false);
                requireActivity().onBackPressed();
            }
        });
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");
        recyclerView.post(() -> {
            adapter.notifyDataSetChanged();
            if (!messages.isEmpty()) {
                recyclerView.scrollToPosition(messages.size() - 1);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "ChatFragment onResume");
        fetchAllChatUsersForCurrentUser();
    }

    private void findOrCreateConversation() {
        swipeRefreshLayout.setRefreshing(true);
        Long userId = (long) sessionManager.getUserId();
        Log.d(TAG, "Finding or creating conversation...");
        chatRepository.getConversationsForUser(userId, new Callback<List<ConversationDTO>>() {
            @Override
            public void onResponse(Call<List<ConversationDTO>> call, Response<List<ConversationDTO>> response) {
                Log.d(TAG, "getConversationsForUser response: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    for (ConversationDTO c : response.body()) {
                        if ((Objects.equals(c.senderId, userId) && Objects.equals(c.receiverId, hospitalId)) ||
                            (Objects.equals(c.receiverId, userId) && Objects.equals(c.senderId, hospitalId))) {
                            conversationId = c.id;
                            Log.d(TAG, "Existing conversation found: " + conversationId);
                            loadMessages();
                            swipeRefreshLayout.setRefreshing(false);
                            return;
                        }
                    }
                    // Not found, create new
                    Log.d(TAG, "No conversation found, creating new...");
                    ConversationRequestDTO req = new ConversationRequestDTO();
                    req.senderId = userId;
                    req.receiverId = hospitalId;
                    chatRepository.createConversation(req, new Callback<ConversationDTO>() {
                        @Override
                        public void onResponse(Call<ConversationDTO> call, Response<ConversationDTO> response) {
                            swipeRefreshLayout.setRefreshing(false);
                            Log.d(TAG, "createConversation response: " + response.code());
                            if (response.isSuccessful() && response.body() != null) {
                                conversationId = response.body().id;
                                Log.d(TAG, "Conversation created: " + conversationId);
                                loadMessages();
                            } else {
                                Log.e(TAG, "Failed to create conversation");
                            }
                        }
                        @Override
                        public void onFailure(Call<ConversationDTO> call, Throwable t) {
                            swipeRefreshLayout.setRefreshing(false);
                            Log.e(TAG, "Network error (createConversation)", t);
                        }
                    });
                } else {
                    swipeRefreshLayout.setRefreshing(false);
                    Log.e(TAG, "Failed to load conversations");
                }
            }
            @Override
            public void onFailure(Call<List<ConversationDTO>> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Network error (getConversationsForUser)", t);
            }
        });
    }

    private void loadMessages() {
        if (conversationId == null) {
            Log.e(TAG, "No conversationId, cannot load messages");
            return;
        }
        swipeRefreshLayout.setRefreshing(true);
        chatRepository.getMessagesForConversation(conversationId, new Callback<List<MessageDTO>>() {
            @Override
            public void onResponse(Call<List<MessageDTO>> call, Response<List<MessageDTO>> response) {
                swipeRefreshLayout.setRefreshing(false);
                messages.clear();
                Log.d(TAG, "getMessagesForConversation response: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    messages.addAll(response.body());
                }
                adapter.notifyDataSetChanged();
                if (messages.isEmpty()) {
                    Log.d(TAG, "No messages yet. Start the conversation!");
                } else {
                    recyclerView.scrollToPosition(messages.size() - 1);
                }
            }
            @Override
            public void onFailure(Call<List<MessageDTO>> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Network error (getMessagesForConversation)", t);
            }
        });
    }

    private void sendMessage() {
        String text = editTextMessage.getText().toString().trim();
        if (text.isEmpty()) return;
        if (conversationId == null && hospitalId != null) {
            Long userId = (long) sessionManager.getUserId();
            ConversationRequestDTO req = new ConversationRequestDTO();
            req.senderId = userId;
            req.receiverId = hospitalId;
            Log.d(TAG, "Creating conversation before sending message...");
            chatRepository.createConversation(req, new Callback<ConversationDTO>() {
                @Override
                public void onResponse(Call<ConversationDTO> call, Response<ConversationDTO> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        conversationId = response.body().id;
                        Log.d(TAG, "Conversation created: " + conversationId);
                        actuallySendMessage(text);
                    } else {
                        Log.e(TAG, "Failed to create conversation");
                    }
                }
                @Override
                public void onFailure(Call<ConversationDTO> call, Throwable t) {
                    Log.e(TAG, "Network error (createConversation)", t);
                }
            });
        } else if (conversationId != null) {
            actuallySendMessage(text);
        }
    }
    private void actuallySendMessage(String text) {
        MessageRequestDTO request = new MessageRequestDTO();
        request.conversationId = conversationId;
        request.senderRole = senderRole;
        request.text = text;
        Log.d(TAG, "Sending message to conversation: " + conversationId);
        chatRepository.sendMessage(request, new Callback<MessageDTO>() {
            @Override
            public void onResponse(Call<MessageDTO> call, Response<MessageDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    editTextMessage.setText("");
                    Log.d(TAG, "Message sent!");
                    loadMessages();
                } else {
                    Log.e(TAG, "Failed to send message");
                }
            }
            @Override
            public void onFailure(Call<MessageDTO> call, Throwable t) {
                Log.e(TAG, "Network error (sendMessage)", t);
            }
        });
    }

    private void fetchAllChatUsers(List<ConversationDTO> conversations) {
        Log.d(TAG, "fetchAllChatUsers called, conversations.size=" + (conversations != null ? conversations.size() : 0));
        UserApiService userApiService = new Retrofit.Builder()
            .baseUrl("http://192.168.1.5:8888/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UserApiService.class);
        for (ConversationDTO conversation : conversations) {
            Integer senderId = conversation.senderId != null ? conversation.senderId.intValue() : null;
            Integer receiverId = conversation.receiverId != null ? conversation.receiverId.intValue() : null;
            Log.d(TAG, "fetchAllChatUsers: senderId=" + senderId + ", receiverId=" + receiverId);
            if (senderId != null) {
                Log.d(TAG, "fetchAllChatUsers: requesting user info for senderId=" + senderId);
                userApiService.getUserById(senderId).enqueue(new retrofit2.Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, retrofit2.Response<User> response) {
                        Log.d(TAG, "fetchAllChatUsers senderId=" + senderId + ", response=" + (response.body() != null ? response.body().toString() : "null"));
                    }
                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        Log.e(TAG, "fetchAllChatUsers senderId=" + senderId + " failed", t);
                    }
                });
            }
            if (receiverId != null && !receiverId.equals(senderId)) {
                Log.d(TAG, "fetchAllChatUsers: requesting user info for receiverId=" + receiverId);
                userApiService.getUserById(receiverId).enqueue(new retrofit2.Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, retrofit2.Response<User> response) {
                        Log.d(TAG, "fetchAllChatUsers receiverId=" + receiverId + ", response=" + (response.body() != null ? response.body().toString() : "null"));
                    }
                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        Log.e(TAG, "fetchAllChatUsers receiverId=" + receiverId + " failed", t);
                    }
                });
            }
        }
    }
    private void fetchAllChatUsersForCurrentUser() {
        Log.d(TAG, "fetchAllChatUsersForCurrentUser called");
        Long userId = (long) sessionManager.getUserId();
        ChatApiService chatApiService = new Retrofit.Builder()
            .baseUrl("http://192.168.1.5:8888/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChatApiService.class);
        chatApiService.getConversationsForUser(userId).enqueue(new Callback<List<ConversationDTO>>() {
            @Override
            public void onResponse(Call<List<ConversationDTO>> call, Response<List<ConversationDTO>> response) {
                Log.d(TAG, "fetchAllChatUsersForCurrentUser onResponse, code=" + response.code() + ", body.size=" + (response.body() != null ? response.body().size() : 0));
                if (response.isSuccessful() && response.body() != null) {
                    fetchAllChatUsers(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<ConversationDTO>> call, Throwable t) {
                Log.e(TAG, "fetchAllChatUsersForCurrentUser onFailure", t);
            }
        });
    }
}
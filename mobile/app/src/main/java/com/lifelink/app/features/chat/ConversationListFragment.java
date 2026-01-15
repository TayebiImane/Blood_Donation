package com.lifelink.app.features.chat;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.lifelink.app.R;
import com.lifelink.app.features.chat.api.ChatApiService;
import com.lifelink.app.features.chat.dto.ConversationDTO;
import com.lifelink.app.features.chat.repository.ChatRepository;
import com.lifelink.app.features.chat.repository.UserRepository;
import com.lifelink.app.network.services.UserApiService;
import com.lifelink.app.session.SessionManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ConversationListFragment extends Fragment {
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private ConversationAdapter adapter;
    private ChatRepository chatRepository;
    private UserRepository userRepository;
    private SessionManager sessionManager;
    private Long userId;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_conversation_list, container, false);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout_conversations);
        recyclerView = view.findViewById(R.id.recycler_view_conversations);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        sessionManager = new SessionManager(requireContext());
        userId = (long) sessionManager.getUserId();
        chatRepository = new ChatRepository(
            new Retrofit.Builder()
                .baseUrl("http://192.168.1.5:8888/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ChatApiService.class)
        );
        String token = sessionManager.getAuthToken();
        userRepository = new UserRepository(
            new Retrofit.Builder()
                .baseUrl("http://192.168.1.5:8888/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(UserApiService.class),
            token != null ? "Bearer " + token : null
        );
        int currentUserId = sessionManager.getUserId();
        String currentUserRole = sessionManager.getCurrentUserRole() != null ? sessionManager.getCurrentUserRole().name().toLowerCase() : "user";
        adapter = new ConversationAdapter(new ArrayList<ConversationDTO>(), this::onConversationClick, userRepository, currentUserId, currentUserRole);
        recyclerView.setAdapter(adapter);
        swipeRefreshLayout.setOnRefreshListener(this::loadConversations);
        loadConversations();
        return view;
    }

    private void loadConversations() {
        swipeRefreshLayout.setRefreshing(true);
        chatRepository.getConversationsForUser(userId, new Callback<List<ConversationDTO>>() {
            @Override
            public void onResponse(Call<List<ConversationDTO>> call, Response<List<ConversationDTO>> response) {
                swipeRefreshLayout.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setConversations(response.body());
                } else {
                    Toast.makeText(getContext(), "Failed to load conversations", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<ConversationDTO>> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(getContext(), "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onConversationClick(ConversationDTO conversation) {
        int otherUserId = (conversation.senderId != null && conversation.senderId.intValue() == userId.intValue())
            ? (conversation.receiverId != null ? conversation.receiverId.intValue() : -1)
            : (conversation.senderId != null ? conversation.senderId.intValue() : -1);
        Bundle args = new Bundle();
        args.putLong("conversationId", conversation.id);
        if (otherUserId > 0) {
            userRepository.getUserById(otherUserId, new retrofit2.Callback<com.lifelink.app.models.User>() {
                @Override
                public void onResponse(retrofit2.Call<com.lifelink.app.models.User> call, retrofit2.Response<com.lifelink.app.models.User> response) {
                    String displayName = null;
                    if (response.isSuccessful() && response.body() != null) {
                        com.lifelink.app.models.User user = response.body();
                        if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                            displayName = user.getUsername();
                        } else if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                            displayName = user.getEmail();
                        } else if (user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()) {
                            displayName = user.getPhoneNumber();
                        }
                    }
                    if (displayName != null && !displayName.isEmpty()) {
                        args.putString("receiverName", displayName);
                    }
                    androidx.navigation.Navigation.findNavController(requireView()).navigate(R.id.chatFragment, args);
                }
                @Override
                public void onFailure(retrofit2.Call<com.lifelink.app.models.User> call, Throwable t) {
                    androidx.navigation.Navigation.findNavController(requireView()).navigate(R.id.chatFragment, args);
                }
            });
        } else {
            androidx.navigation.Navigation.findNavController(requireView()).navigate(R.id.chatFragment, args);
        }
    }

    private void onConversationClick(ConversationDTO conversation, String receiverName) {
        Bundle args = new Bundle();
        args.putLong("conversationId", conversation.id);
        if (receiverName != null && !receiverName.isEmpty()) {
            args.putString("receiverName", receiverName);
        }
        androidx.navigation.Navigation.findNavController(requireView()).navigate(R.id.chatFragment, args);
    }
}

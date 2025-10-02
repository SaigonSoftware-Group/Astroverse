import { ChartNoAxesColumnDecreasingIcon } from "lucide-vue-next";
import axios from "../config/axios";

// Upload novel cover image
export const uploadNovelImage = async (file) => {
    try {
        const response = await axios.post('/novel/upload', file, {
            headers: {
                'Content-Type': 'multipart/form-data',
            },
        })

        console.log('Novel image upload response:', response.data); // Log the response data

        return response.data;
    } catch (error) {
        console.error('Upload novel image failed:', error);
        throw error.response?.data || { message: 'Upload novel image failed. Please try again.' };
    }
};

///////////////// Novel related functions /////////////////
// Get all novels
export const getNovels = async () => {
  const response = await axios.get("/novel", {
    withCredentials: true,
  });
  return response.data;
};

// Get novel by id
export const getNovelById = async (id) => {
  const response = await axios.get(`/novel/${id}`);
  return response.data;
};

// Get novels by author id
export const getNovelsByAuthor = async (authorId) => {
  try {
    const response = await axios.get(`/novel/author/${authorId}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by author ID:", error);
    throw error;
  }
};


// Get novels by genre id with pagination
export const getNovelsByGenre = async (genreId, currentPage, pageSize) => {
  try {
    const response = await axios.get(`/novel/genre/${genreId}?page=${currentPage}&size=${pageSize}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by genre ID:", error);
    throw error;
  }
};

export const getNovelsPaginated = async (currentPage, pageSize, sort) => {
  try {
    const response = await axios.get(`/novel/paginated?page=${currentPage}&size=${pageSize}&sort=${sort}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels with pagination:", error);
    throw error;
  }
};

export const getNovelsApproved = async (currentPage, pageSize, sort) => {
  try {
    const response = await axios.get(`/novel/approved?page=${currentPage}&size=${pageSize}&sort=${sort}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels with pagination:", error);
    throw error;
  }
};

// Get novels by top views with limit
export const getNovelsByTopViewsWithLimit = async (limit) => {
  try {
    const response = await axios.get(`/novel/top/views?limit=${limit}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by top views:", error);
    throw error;
  }
}

// Get novels by top likes with limit
export const getNovelsByTopLikesWithLimit = async (limit) => {
  try {
    const response = await axios.get(`/novel/top/likes?limit=${limit}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by top likes:", error);
    throw error;
  }
}

// Get novels by topViews with pagination
export const getNovelsByTopViews = async (currentPage, pageSize) => {
  try {
    const response = await axios.get(`/novel/top/viewList?page=${currentPage}&size=${pageSize}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by top views:", error);
    throw error;
  }
}

// Get novels by top likes with pagination
export const getNovelsByTopLikes = async (currentPage, pageSize) => {
  try {
    const response = await axios.get(`/novel/top/likeList?page=${currentPage}&size=${pageSize}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by top likes:", error);
    throw error;
  }
}

// Get novels by top upvotes with pagination
export const getNovelsByTopUpVotes = async (currentPage, pageSize) => {
  try {
    const response = await axios.get(`/novel/top/upvoteList?page=${currentPage}&size=${pageSize}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by top upvotes:", error);
    throw error;
  }
}

// Get novels by top upvotes with pagination
export const getNovelsByTopFollows = async (currentPage, pageSize) => {
  try {
    const response = await axios.get(`/novel/top/followList?page=${currentPage}&size=${pageSize}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by top upvotes:", error);
    throw error;
  }
}

export const getNovelsByKeyWord = async (currentPage, pageSize, searchKeyword) => {
  try {
    const response = await axios.get(`/novel/search?page=${currentPage}&size=${pageSize}&keyword=${searchKeyword}`);
    return response.data;
  } catch (error) {
    console.error("Error getting novels by search keyword:", error);
    throw error;
  }
}

// Create a new novel
export const createNovel = async (novelData) => {
  try {
    console.log("Novel data:", novelData); // Log the novel data

    const response = await axios.post("/novel", novelData);
    return response.data;
  }
  catch (error) {
    console.error("Error creating novel:", error);
    throw error;
  }
};

// update a novel by id
export const updateNovelById = async (id, novelData) => {
  console.log("Novel update data:", novelData); // Log the novel data
  try {
    const response = await axios.patch(`/novel/${id}`, novelData);
    console.log("Novel updated response:", response.data); // Log the updated novel response
    return response.data;
  } catch (error) {
    console.error("Error updating novel:", error);
    throw error;
  }
};


// Delete a novel by id
export const deleteNovelById = async (id) => {
  try {
    const response = await axios.delete(`/novel/${id}`);
    return response.data;
  } catch (error) {
    console.error("Error deleting novel:", error);
    throw error;
  }
};


///////////////// Chapter related functions /////////////////
// Get chapter by id
export const getChapterById = async (id) => {
  try {
    const response = await axios.get(`/chapter/${id}`);

    // console.log("Chapter response:", response.data); // Log the chapter response

    return response.data;
  } catch (error) {
    console.error("Error getting chapter by ID:", error);
    throw error;
  }
};

export const getChaptersByIds = async (chapterIds) => {
  try {
    const response = await axios.post("/chapter/batch", chapterIds);
    console.log("Response from /chapter/batch:", response.data); // Log the raw response
    return response.data;
  } catch (error) {
    console.error("Error getting chapters by IDs:", error);
    throw error;
  }
};

export const getChaptersByNovelId = async (novelId) => {
  try {
    const response = await axios.get(`/chapter/novel/${novelId}`);
    return response.data;
  }
  catch (error) {
    console.error("Error getting chapters by novel ID:", error);
    throw error;
  }
};

// Create a new chapter for a novel
export const createChapter = async (chapterData) => {
  try {
    console.log("Chapter data:", chapterData); // Log the chapter data
    const response = await axios.post("/chapter", chapterData);
    return response.data;
  } catch (error) {
    console.error("Error creating chapter:", error);
    throw error;
  }
};

// update a chaper by id
export const updateChapterById = async (id, chapterData) => {
  console.log("Chapter will be updated with data:", chapterData); // Log the chapter data
  try {
    const response = await axios.put(`/chapter/${id}`, chapterData);
    return response.data;
  } catch (error) {
    console.error("Error updating chapter:", error);
    throw error;
  }
};

// Delete a chapter by id
export const deleteChapterById = async (id) => {
  try {
    const response = await axios.delete(`/chapter/${id}`);
    return response.data;
  } catch (error) {
    console.error("Error deleting chapter:", error);
    throw error;
  }
};

// Approve a chapter by id
export const approveChapterById = async (id) => {
  try {
    const response = await axios.post(`/chapter/${id}/approve`);
    return response.data;
  } catch (error) {
    console.error("Error approving chapter:", error);
    throw error;
  }
};

// Disapprove a chapter by id
export const disapproveChapterById = async (id) => {
  try {
    const response = await axios.post(`/chapter/${id}/disapprove`);
    return response.data;
  } catch (error) {
    console.error("Error rejecting chapter:", error);
    throw error;
  }
};


////////// Genre related functions /////////////
// Get all genres
export const getAllGenres = async () => {
  const response = await axios.get("/genre/all");
  return response.data;
}

// Create a new genre
export const createGenre = async (genreData) => {
  try {
    // console.log("Genre data:", genreData); // Log the genre data
    const response = await axios.post("/genre", genreData);
    return response.data;
  } catch (error) {
    console.error("Error creating genre:", error);
    throw error;
  }
};

// Get genre by id
export const getGenreById = async (id) => {
  try {
    const response = await axios.get(`/genre/${id}`);
    return response.data;

  } catch (error) {
    console.error("Error getting genre by ID:", error);
    throw error;
  }
};

// Get genre by slug
export const getGenreBySlug = async (slug) => {
  try {
    const response = await axios.get(`/genre/slug/${slug}`);
    return response.data;
  } catch (error) {
    console.error("Error getting genre by slug:", error);
    throw error;
  }
}


// Update a genre by id
export const updateGenreById = async (id, genreData) => {
  console.log("Genre update data:", genreData); // Log the genre data
  try {
    const response = await axios.put(`/genre/${id}`, genreData);
    return response.data;
  } catch (error) {
    console.error("Error updating genre:", error);
    throw error;
  }
}


// Delete a genre by id
export const deleteGenreById = async (id) => {
  try {
    const response = await axios.delete(`/genre/${id}`);
    return response.data;
  } catch (error) {
    console.error("Error deleting genre:", error);
    throw error;
  }
};
export const getNovelsByNovelIds = async (novelIdPayload) => {
  try {
    console.log("Sending payload to /novel/by-ids:", novelIdPayload); // Log the payload being sent
    const response = await axios.post(`/novel/by-ids`, novelIdPayload);
    console.log("Response from /novel/by-ids:", response.data); // Log the raw response
    return response.data; // The backend returns the full ApiResponse structure
  } catch (error) {
    console.error("Error getting novels by IDs:", error.response?.data || error.message);
    throw error.response?.data || { message: 'Error getting novels by IDs. Please try again.' };
  }
};
export const getCommentTreeByTarget = async (targetId, targetType) => {
  try {
    console.log("Fetching comment tree for targetId:", targetId, "and targetType:", targetType); // Log the parameters
    const response = await axios.get(`/comment/target/${targetId}/type/${targetType}/tree`);
    return response.data;
  } catch (error) {
    console.error("Error getting comment tree:", error);
    throw error;
  }
}
export const createComment = async (commentData) => {
  try {
    console.log("Comment data:", commentData); // Log the comment data
    const response = await axios.post("/comment", commentData);
    return response.data;
  } catch (error) {
    console.error("Error creating comment:", error);
    throw error;
  }
}
export const increaseChapterView = async (accountId, novelId, chapterId) => {
  try {
    // Using query parameters instead of request body
    const response = await axios.patch(`/chapter/${accountId}/view?novelId=${novelId}&chapterId=${chapterId}`);

    console.log(`Response from /chapter/${accountId}/view:`, response.data);
    return response.data;
  } catch (error) {
    console.error(`Error increasing chapter view for ${accountId}:`, error.response?.data || error.message);
    throw error.response?.data || { message: 'Increase chapter view failed. Please try again.' };
  }
}
export const likeComment = async (commentId, userId) => {
  try {
    // Assuming userId is passed as a query parameter as per the controller
    const response = await axios.patch(`/comment/${commentId}/like?userId=${userId}`);
    console.log("Like comment response:", response.data);
    return response.data; // Returns the full ApiResponse structure
  } catch (error) {
    console.error(`Error liking comment ${commentId} by user ${userId}:`, error.response?.data || error.message);
    // Re-throw the specific error structure from the backend if available
    throw error.response?.data || { message: 'Liking comment failed. Please try again.' };
  }
};

export const unlikeComment = async (commentId, userId) => {
  try {
    // Assuming userId is passed as a query parameter as per the controller
    const response = await axios.patch(`/comment/${commentId}/unlike?userId=${userId}`);
    console.log("Unlike comment response:", response.data);
    return response.data; // Returns the full ApiResponse structure
  } catch (error) {
    console.error(`Error unliking comment ${commentId} by user ${userId}:`, error.response?.data || error.message);
    // Re-throw the specific error structure from the backend if available
    throw error.response?.data || { message: 'Unliking comment failed. Please try again.' };
  }
};
export const rateNovel = async (novelId, accountId, rating) => {
  try {
    const response = await axios.post(`/rating`, {
      novelId: novelId,
      accountId: accountId,
      rating: rating
    });
    console.log("Rate novel response:", response.data); // Log the response data
    return response.data; // The backend returns the full ApiResponse structure
  } catch (error) {
    console.error(`Error rating novel ${novelId} by account ${accountId}:`, error.response?.data || error.message);
    throw error.response?.data || { message: 'Rate novel failed. Please try again.' };
  }
}
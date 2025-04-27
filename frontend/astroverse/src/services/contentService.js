import { ChartNoAxesColumnDecreasingIcon } from "lucide-vue-next";
import axios from "../config/axios";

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

export const getNovelsPaginated = async (currentPage, pageSize) => {
  try {
    const response = await axios.get(`/novel/paginated?page=${currentPage}&size=${pageSize}`);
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



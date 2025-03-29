import axios from "../config/axios";

// Get all novels
export const getNovels = async () => {
  const response = await axios.get("/novel");
  return response.data;
};

// Get novel by id
export const getNovelById = async (id) => {
  const response = await axios.get(`/novel/${id}`);
  return response.data;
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

// Get all genres
export const getAllGenres = async () => {
  const response = await axios.get("/genre/all");
  return response.data;
}

// Create a new genre
export const createGenre = async (genreData) => {
  try {
    console.log("Genre data:", genreData); // Log the genre data
    const response = await axios.post("/genre", genreData);
    return response.data;
  } catch (error) {
    console.error("Error creating genre:", error);
    throw error;
  }
};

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
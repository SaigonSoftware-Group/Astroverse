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

export default {
    data() {
        return {
            pagination: {
                chapterList: {
                    currentPage: 1,
                    rowsPerPage: 1,
                    numberOfItems: 10,
                },

                likedNovels: {
                    currentPage: 1,
                    rowsPerPage: 1,
                    numberOfItems: 10,
                },
            }
        };
    },

    computed: {

    },

    methods: {
        calculateTotalPages(listType) {
            const { rowsPerPage, numberOfItems } = this.pagination[listType];

            const totalPages = listType === 'chapterList' ?
                Math.ceil(this.chapters.length / (rowsPerPage * numberOfItems)) :
                Math.ceil(this.likedNovels.length / (rowsPerPage * numberOfItems));

            // console.log(`Calculating total pages for ${listType}:`, totalPages);

            return totalPages;
        },

        paginatedList(listType) {
            const { currentPage, rowsPerPage, numberOfItems } = this.pagination[listType];
            const start = (currentPage - 1) * rowsPerPage * numberOfItems;
            const end = start + rowsPerPage * numberOfItems;

            // console.log(`Paginated list for ${listType}:`, this.novels.slice(start, end));
            if (listType === 'chapterList') {
                return this.chapters.slice(start, end);
            }
            return this.likedNovels.slice(start, end);
        },


        nextPage(listType) {
            const totalPages = this.calculateTotalPages(listType);
            if (this.pagination[listType].currentPage < totalPages) {
                this.pagination[listType].currentPage++;
            }
        },
        previousPage(listType) {
            if (this.pagination[listType].currentPage > 1) {
                this.pagination[listType].currentPage--;
            }
        },
        goToPage(listType, page) {
            const totalPages = this.calculateTotalPages(listType);
            if (page > 0 && page <= totalPages) {
                this.pagination[listType].currentPage = page;
            }
        },
    },
};
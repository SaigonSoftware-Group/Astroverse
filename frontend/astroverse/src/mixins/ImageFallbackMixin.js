export default {
    data() {
        return {
            
            fallbackImageUrls: [
                'https://i.pinimg.com/736x/8a/bd/24/8abd24f6cefc24244e0c1e5c49d00353.jpg',
                'https://i.pinimg.com/736x/1b/18/51/1b185152222ceb227bf0413a18b91ebd.jpg', 
                'https://i.pinimg.com/736x/5e/e6/39/5ee639f6eb4d8dfda8caf32aef13f93a.jpg', 
                'https://i.pinimg.com/736x/22/f1/fe/22f1fe1620a308c4674056920f216711.jpg',
                'https://i.pinimg.com/736x/da/a7/ef/daa7efa6374f4a2da237b03dedb75ce6.jpg',
                'https://i.pinimg.com/736x/06/18/b3/0618b3ce554eae214e2a3c12d713dadf.jpg',
                'https://i.pinimg.com/736x/a9/22/0e/a9220e597fdd895f3da55d2e67460e1c.jpg',
                'https://i.pinimg.com/736x/b4/67/85/b46785107c8687aa0a02e85286a3924c.jpg',

            ],
        };
    },
    methods: {
        handleImageError(event) {
            if (this.fallbackImageUrls.length > 0) {
                const randomIndex = Math.floor(Math.random() * this.fallbackImageUrls.length);
                event.target.src = this.fallbackImageUrls[randomIndex];
            } else {
                console.error("No fallback images available.");
            }
        }
    }
}
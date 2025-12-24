class GaraFooter extends HTMLElement {
    connectedCallback() {
        this.innerHTML = `

        <footer class="footer-section">
            <div class="footer-content">
                <div class="footer-column">
                    <h4>About GA•RA</h4>
                    <ul class="footer-links">
                        <li><a href="#">Our Story</a></li>
                        <li><a href="#">Craftsmanship</a></li>
                        <li><a href="#">Sustainability</a></li>
                        <li><a href="#">Press</a></li>
                        <li><a href="#">Careers</a></li>
                    </ul>
                </div>
                <div class="footer-column">
                    <h4>Customer Care</h4>
                    <ul class="footer-links">
                        <li><a href="#">Contact Us</a></li>
                        <li><a href="#">Shipping & Delivery</a></li>
                        <li><a href="#">Returns & Exchanges</a></li>
                        <li><a href="#">Size Guide</a></li>
                        <li><a href="#">Jewelry Care</a></li>
                    </ul>
                </div>
                <div class="footer-column">
                    <h4>Collections</h4>
                    <ul class="footer-links">
                        <li><a href="#">Engagement Rings</a></li>
                        <li><a href="#">Wedding Bands</a></li>
                        <li><a href="#">Fine Jewelry</a></li>
                        <li><a href="#">Holiday Gifts</a></li>
                    </ul>
                </div>
            </div>

            <div class="footer-bottom">
                <div class="social-links">
                    <a href="#"><i class="bi bi-instagram"></i></a>
                    <a href="#"><i class="bi bi-facebook"></i></a>
                    <a href="#"><i class="bi bi-twitter"></i></a>
                </div>
                <p class="copyright">
                    © 2025 GA•RA Jewelry. All Rights Reserved.
                </p>
            </div>
        </footer>

        `;
    }
}

customElements.define("gara-footer", GaraFooter);

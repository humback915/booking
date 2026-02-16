import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { Header } from './components/Header';
import { HomePage } from './pages/HomePage';
import { LoginPage } from './pages/LoginPage';
import { SignupPage } from './pages/SignupPage';
import { ConcertListPage } from './pages/ConcertListPage';
import { ConcertDetailPage } from './pages/ConcertDetailPage';
import { QueuePage } from './pages/QueuePage';
import { SeatSelectionPage } from './pages/SeatSelectionPage';
import { PaymentPage } from './pages/PaymentPage';

function App() {
  return (
    <BrowserRouter>
      <div className="min-h-screen bg-gray-50">
        <Header />
        <main>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/signup" element={<SignupPage />} />
            <Route path="/concerts" element={<ConcertListPage />} />
            <Route path="/concerts/:id" element={<ConcertDetailPage />} />
            <Route path="/queue/:concertId" element={<QueuePage />} />
            <Route path="/seats/:concertId" element={<SeatSelectionPage />} />
            <Route path="/payment/:concertId" element={<PaymentPage />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}

export default App;

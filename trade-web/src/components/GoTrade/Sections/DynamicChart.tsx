import dynamic from 'next/dynamic';

// Sử dụng dynamic import cho AdvancedChart
const DynamicAdvancedChart = dynamic(() => import('react-tradingview-embed').then(module => module.AdvancedChart), {
    loading: () => <p>Loading Chart...</p>,
    ssr: false, // Tắt Server-side Rendering
});

export default DynamicAdvancedChart;

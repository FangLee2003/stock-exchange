import React, {ReactElement} from 'react';
import Layout from "@/container/Web/Layout/Layout";
import styles from "@/components/About/About.module.scss"
import useService from "@/hooks/useService";


const Review = () => {
    const {translate} = useService();

    const benefit_items = [
        {
            title: "Diversification",
            text: "Low initial investment. Start with the smallest initial investment or less significant capital to grow your portfolio with time."
        },
        {
            title: "Diversification",
            text: "Low initial investment. Start with the smallest initial investment or less significant capital to grow your portfolio with time."
        },
        {
            title: "Diversification",
            text: "Low initial investment. Start with the smallest initial investment or less significant capital to grow your portfolio with time."
        },
        {
            title: "Diversification",
            text: "Low initial investment. Start with the smallest initial investment or less significant capital to grow your portfolio with time."
        },
        {
            title: "Diversification",
            text: "Low initial investment. Start with the smallest initial investment or less significant capital to grow your portfolio with time."
        },
        {
            title: "Diversification",
            text: "Low initial investment. Start with the smallest initial investment or less significant capital to grow your portfolio with time."
        }
    ];
    return (
        <div className={styles["review"]}>
            <img src={"/bg_forex.jpg"} className='w-full object-cover sm:h-52 h-40' alt={"bg-forex"}/>
            <div className='bg-white p-10'>
                <p className={styles["sub-title"]}>
                    Forex or Forex Exchange is a place where the world’s various currencies are traded. Due to the fact
                    it has no centralized marketplace, currencies can be traded 24 hours for 5 days except weekends.
                    The forex market is the largest financial market in the world with its huge liquidity and with a
                    daily volume of $6.6 trillion which is almost 10 times larger than the stock market.
                    Exclusive Trade offers a wide range of the latest products, state-of-the-art trading tools,
                    platforms, and accounts to diversify your trading portfolio.
                </p>
            </div>
            <div className='grid grid-cols-1 md:grid-cols-3 gap-4 m-8'>
                <label className='md:col-span-3 text-center text-xl text-dark font-semibold mb-4'>Benefits of Trading
                    Spot Metals</label>
                {benefit_items.map((item, index) => {
                    return (
                        <div key={index} className='flex'>
                            <img src="https://img.icons8.com/ios/50/F46D75/checked-2--v1.png"
                                 className="w-auto h-10 mr-4" alt="checked-2--v1"/>
                            <div className='flex flex-col gap-2'>
                                <label className='text-dark font-semibold'>{item.title}</label>
                                <label className='text-sm'>{item.text}</label>
                            </div>
                        </div>
                    )
                })}

            </div>
        </div>
    );
};

Review.getLayout = function getLayout(page: ReactElement) {

    return (
        <Layout className="w-full" bodyStyle={"bg-white"}>
            {page}
        </Layout>
    )
}
export default Review;
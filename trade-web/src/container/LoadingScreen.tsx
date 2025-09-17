import React from 'react';
import Logo from "@/components/Logo";

const LoadingGoTradeScreen = () => {
    return (
        <div className={"absolute h-[90%] mt-12 z-10 flex w-full"}>
            <div className={"w-full h-full flex justify-center items-center"}>
                <div role="status">
                    <div className="max-w-screen-sm p-10 space-y-10">
                        <Logo/>
                        <div className="relative h-2 overflow-hidden rounded-full bg-gray-300">
                            <div id="progress"
                                 className="animate-pulse absolute h-full w-1/2 rounded-full bg-green-500"></div>
                        </div>
                    </div>
                    <span className="sr-only">Loading...</span>
                </div>
            </div>
        </div>
    );
};

export default LoadingGoTradeScreen;

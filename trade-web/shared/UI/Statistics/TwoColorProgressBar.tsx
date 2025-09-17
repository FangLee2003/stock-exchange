import {Line} from "rc-progress";
import React from "react";
import Card from "@/UI/Statistics/Card";
import {ReactFCWithChildren} from "@/types";
import {ITradingMaster} from "@/types/statistics";
import {convertStringToFixed} from "@/utils/help";

const TwoColorProgressBar: ReactFCWithChildren<{
    // item: ITradingMaster
    completedTitle: any,
    remainingTitle?: any,
    completedPercentage: any,
    remainingPercentage?: any,
}> = ({
          // item,
          completedTitle,
          remainingTitle,
          completedPercentage,
          remainingPercentage
      }) => {
    return (
        <div className='text-sm'>
            <div className='flex justify-between text-xs text-t-normal mb-2'>
                <span className=''>{completedTitle}</span>
                {remainingTitle && <span className=''>{remainingTitle}</span>}
            </div>
            <div className='flex justify-between mb-2'>
                <span className='text-secondary'>{convertStringToFixed(completedPercentage)}%</span>
                {remainingPercentage &&
                    <span className='text-accent'>{convertStringToFixed(remainingPercentage)}%</span>}
            </div>
            <Line
                percent={completedPercentage}
                strokeColor="#4AC09C"
                trailColor={remainingTitle ? "#F46D75" : "#DDDDDD"}
            />
        </div>
    );
}

export default TwoColorProgressBar;
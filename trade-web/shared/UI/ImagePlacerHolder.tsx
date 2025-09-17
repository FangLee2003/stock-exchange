import React from 'react';
import Skeleton from "react-loading-skeleton";
import ModalImage from "react-modal-image";
const ImagePlacerHolder = ({value ="", defaultValue ="",className = "", ...props}) => {
    value = props?.src ? props.src : value;
    return (
        <React.Fragment>
            {value === 'loading' && <Skeleton height={"100%"} {...props} />}
            {value !== 'loading' &&
                // eslint-disable-next-line react/jsx-no-undef
                <ModalImage
                    small={!value ? defaultValue : value}
                    medium={!value ? defaultValue : value}
                    className={className?className :"w-40 h-40"}
                    hideDownload={true}
                    alt=""
                />
                // <img src={!value ? defaultValue : value} alt="value" {...props}/>
            }
        </React.Fragment>
    );
};

export default ImagePlacerHolder;
